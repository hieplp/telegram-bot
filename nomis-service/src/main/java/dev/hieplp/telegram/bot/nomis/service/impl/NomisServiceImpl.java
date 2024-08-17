package dev.hieplp.telegram.bot.nomis.service.impl;

import dev.hieplp.telegram.bot.common.util.TelegramUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.nomis.config.Profile;
import dev.hieplp.telegram.bot.nomis.service.NomisService;
import dev.hieplp.telegram.bot.nomis.util.NomisUtil;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;

import java.time.Duration;
import java.util.List;

import static dev.hieplp.telegram.bot.nomis.verticle.NomisVerticle.PROFILES;

@Slf4j
@RequiredArgsConstructor
public class NomisServiceImpl implements NomisService {

    private static final String HOST = "https://cms-tg.nomis.cc/api/ton-twa-users";

    private static final String R_TG_USER_ID = "telegram_user_id";
    private static final String R_TG_USERNAME = "telegram_username";
    private static final String R_REFERRER = "referrer";

    private static final String R_USER_ID = "user_id";
    private static final String R_ID = "id";

    private static final String R_NEXT_FARM_CLAIM_AT = "nextFarmClaimAt";

    private static final String H_X_APP_INIT_DATA = "x-app-init-data";

    private final Vertx vertx;

    @Override
    public void register(List<Profile> profiles) {
        log.info("Register profiles: {}", profiles);
        profiles.forEach(profile -> {
            var telegramUser = TelegramUtil.getTelegramUser(profile.getQueryId());
            profile.setTgUserId(telegramUser.getId());
            profile.setTgUsername(telegramUser.getUsername());
            this.save(profile);
        });
        log.debug("Registered profiles: {}", PROFILES);
    }

    @Override
    public Future<Profile> login(String id) {
        log.info("Login with id: {}", id);

        var profile = PROFILES.get(id);

        if (ObjectUtils.isNotEmpty(profile.getNomisId())) {
            log.debug("Profile nomis id is valid: {}", profile);
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            payload.put(R_TG_USER_ID, profile.getTgUserId());
            payload.put(R_TG_USERNAME, profile.getTgUsername());
            payload.put(R_REFERRER, "opwkeEpLRH");

            //
            var headers = NomisUtil.getHeaders(payload);
            headers.add(H_X_APP_INIT_DATA, profile.getQueryId());

            WebUtil.post(vertx, HOST + "/auth/", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Login successfully: {}", buffer);
                        var data = NomisUtil.toData(buffer);

                        //
                        var nomisId = data.getString(R_ID);
                        profile.setNomisId(nomisId);

                        //
                        this.save(profile);

                        // Complete promise
                        promise.complete(profile);
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Profile> getNomisProfile(Profile profile) {
        log.info("Get nomis profile for profile: {}", profile);
        return Future.future(promise -> {
            var headers = NomisUtil.getHeaders(profile);
            var url = HOST + "/farm-data?user_id=" + profile.getNomisId();
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get nomis profile successfully: {}", buffer);
                        var data = NomisUtil.toData(buffer);

                        //
                        var nextFarmClaimAt = NomisUtil.toMillis(data, R_NEXT_FARM_CLAIM_AT);
                        profile.setNextFarmClaimedAt(nextFarmClaimAt);

                        //
                        this.save(profile);

                        //
                        promise.complete(profile);
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void claimFarm(String id) {
        log.info("Claim farm with id: {}", id);

        // Get profile
        final var profile = Future.await(this.login(id));

        // Check can claim farm
        if (profile.canNotClaimFarm()) {
            log.warn("Can not claim farm: {}", profile);
            return;
        }

        // Get nomis profile
        final var nomisProfile = Future.await(this.getNomisProfile(profile));

        //
        var needToStart = nomisProfile.getNextFarmClaimedAt() == 0;

        // Check can claim farm
        if (!needToStart && nomisProfile.canClaimFarm()) {
            Future.await(this.claimFarm(profile)
                    .onSuccess(res -> log.info("Claim farm successfully"))
                    .onFailure(err -> log.error("Claim farm failed: ", err)));
            needToStart = true;
        }

        // Start farm
        if (needToStart) {
            this.startFarm(profile)
                    .onSuccess(res -> log.info("Start farm successfully"))
                    .onFailure(err -> log.error("Start farm failed: ", err));
        }
    }

    @Override
    public Future<Void> startFarm(Profile profile) {
        log.info("Start farm for profile: {}", profile);
        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            payload.put(R_USER_ID, profile.getNomisId());

            //
            var headers = NomisUtil.getHeaders(profile, payload);
            headers.add(H_X_APP_INIT_DATA, profile.getQueryId());

            //
            WebUtil.post(vertx, HOST + "/start-farm", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Start farm successfully: {}", buffer);

                        //
                        var data = NomisUtil.toData(buffer);

                        //
                        var nextFarmClaimAt = NomisUtil.toMillis(data, R_NEXT_FARM_CLAIM_AT);
                        profile.setNextFarmClaimedAt(nextFarmClaimAt);

                        //
                        this.save(profile);

                        //
                        promise.complete();
                    })
                    .onFailure(promise::fail);

        });
    }

    @Override
    public Future<Void> claimFarm(Profile profile) {
        log.info("Claim farm for profile: {}", profile);
        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            payload.put(R_USER_ID, profile.getNomisId());

            //
            var headers = NomisUtil.getHeaders(profile, payload);
            headers.add(H_X_APP_INIT_DATA, profile.getQueryId());

            //
            WebUtil.post(vertx, HOST + "/claim-farm", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Claim farm successfully: {}", buffer);

                        profile.setNextFarmClaimedAt(System.currentTimeMillis() + Duration.ofHours(7).toMillis());

                        //
                        this.save(profile);

                        //
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private void save(Profile profile) {
        PROFILES.put(profile.getId(), profile);
        log.debug("Saved profile: {}", profile);
    }

}
