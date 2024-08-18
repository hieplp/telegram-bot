package dev.hieplp.telegram.bot.tabizoo.service.impl;

import dev.hieplp.telegram.bot.common.util.TimeUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.tabizoo.config.Profile;
import dev.hieplp.telegram.bot.tabizoo.service.TabiZooService;
import dev.hieplp.telegram.bot.tabizoo.util.TabiZooUtil;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;

import static dev.hieplp.telegram.bot.tabizoo.verticle.TabiZooVerticle.PROFILES;

@Slf4j
@RequiredArgsConstructor
public class TabiZooServiceImpl implements TabiZooService {

    private static final String HOST = "https://app.tabibot.com/api";

    private static final String R_USER = "user";
    private static final String R_HAS_CHECKED_IN = "hasCheckedIn";
    private static final String R_NEXT_CLAIM_TIME = "nextClaimTime";
    private static final String R_LEVEL = "level";
    private static final String R_COINS = "coins";

    private final Vertx vertx;

    @Override
    public void register(List<Profile> profiles) {
        log.info("Register profiles: {}", profiles);
        profiles.forEach(this::save);
        log.debug("Registered profiles: {}", PROFILES);
    }

    @Override
    public Future<Profile> getUserInfo(String id) {
        log.info("Get user info with id: {}", id);
        var profile = PROFILES.get(id);
        return Future.future(promise -> {
            var payload = new JsonObject();
            var headers = TabiZooUtil.getHeaders(profile);
            WebUtil.post(vertx, HOST + "/user/sign-in", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Get user info successfully: {}", buffer);

                        //
                        var data = TabiZooUtil.toData(buffer);

                        //
                        var user = data.getJsonObject(R_USER);

                        //
                        var level = user.getInteger(R_LEVEL, 0);
                        profile.setLevel(level);

                        //
                        var coins = user.getLong(R_COINS, 0L);
                        profile.setCoins(coins);

                        //
                        var hasCheckedIn = user.getBoolean(R_HAS_CHECKED_IN, false);
                        if (hasCheckedIn) {
                            var tomorrow = TimeUtil.tomorrow();
                            profile.setNextCheckinAt(tomorrow);
                        }

                        //
                        this.save(profile);

                        promise.complete(profile);
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void checkin(String id) {
        log.info("Checkin with id: {}", id);

        var profile = Future.await(this.getUserInfo(id));

        if (profile.canNotCheckin()) {
            log.warn("Can not checkin: {}, nextCheckinAt: {}", profile.getId(), profile.getNextCheckinAt());
            return;
        }

        this.claimCheckin(profile)
                .onSuccess(res -> log.info("Checkin successfully"))
                .onFailure(err -> log.error("Checkin failed: ", err));
    }

    @Override
    public Future<Void> claimCheckin(Profile profile) {
        log.info("Claim checkin with id: {}", profile.getId());
        return Future.future(promise -> {
            var payload = new JsonObject();
            var headers = TabiZooUtil.getHeaders(profile, payload);
            WebUtil.post(vertx, HOST + "/user/check-in", profile, headers, payload)
                    .onSuccess(buffer -> {
                        var data = TabiZooUtil.toData(buffer);
                        log.debug("Claim checkin successfully: {}", data);

                        //
                        var tomorrow = TimeUtil.tomorrow();
                        profile.setNextCheckinAt(tomorrow);
                        this.save(profile);

                        //
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void claimFarm(String id) {
        log.info("Claim farm with id: {}", id);

        // Get profile
        var profile = PROFILES.get(id);

        // Check can claim farm
        if (profile.canNotClaim()) {
            log.warn("Can not claim farm: {}, nextClaimedAt: {}", profile.getId(), profile.getNextClaimedAt());
            return;
        }

        profile = Future.await(this.getMiningInfo(profile));

        if (profile.canNotClaim()) {
            log.warn("Still can not claim farm: {}, nextClaimedAt: {}", profile.getId(), profile.getNextClaimedAt());
            return;
        }

        // Claim farm
        this.claimFarm(profile)
                .onSuccess(res -> log.info("Claim farm successfully"))
                .onFailure(err -> log.error("Claim farm failed: ", err));
    }

    @Override
    public Future<Profile> getMiningInfo(Profile profile) {
        log.info("Get mining info for profile: {}", profile);
        return Future.future(promise -> {
            var headers = TabiZooUtil.getHeaders(profile);
            WebUtil.get(vertx, HOST + "/mining/info", profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get mining info successfully: {}", buffer);
                        var data = TabiZooUtil.toData(buffer);

                        //
                        var nextClaimTime = data.getString(R_NEXT_CLAIM_TIME);
                        var nextClaimedAt = TimeUtil.toMillis(nextClaimTime);
                        profile.setNextClaimedAt(nextClaimedAt);

                        //
                        this.save(profile);

                        promise.complete(profile);
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> claimFarm(Profile profile) {
        log.info("Claim farm for profile: {}", profile);
        return Future.future(promise -> {
            var payload = new JsonObject();
            var headers = TabiZooUtil.getHeaders(profile, payload);
            WebUtil.post(vertx, HOST + "/mining/claim", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Claim farm successfully: {}", buffer);

                        profile.setNextClaimedAt(System.currentTimeMillis() + Duration.ofHours(8).toMillis());
                        this.save(profile);

                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public void upgradeFarm(String id) {
        log.info("Upgrade farm with id: {}", id);
        var profile = Future.await(this.getUserInfo(id));
        var level = profile.getLevel();
        var coins = profile.getCoins();
        var cost = TabiZooUtil.getLevelUpCost(level);
        while (cost.compareTo(BigDecimal.valueOf(coins)) <= 0) {
            try {
                profile = Future.await(this.upgradeFarm(profile));
                level = profile.getLevel();
                coins = profile.getCoins();
                cost = TabiZooUtil.getLevelUpCost(level);
            } catch (Exception e) {
                log.error("Upgrade farm failed: ", e);
                break;
            }
        }
    }

    @Override
    public Future<Profile> upgradeFarm(Profile profile) {
        return Future.future(promise -> {
            var payload = new JsonObject();
            var headers = TabiZooUtil.getHeaders(profile, payload);
            WebUtil.post(vertx, HOST + "/user/level-up", profile, headers, payload)
                    .onSuccess(buffer -> {
                        var data = TabiZooUtil.toData(buffer);
                        log.debug("Upgrade farm successfully: {}", data);

                        //
                        var level = data.getInteger(R_LEVEL, 0);
                        profile.setLevel(level);

                        //
                        var coins = data.getLong(R_COINS, 0L);
                        profile.setCoins(coins);

                        //
                        this.save(profile);

                        promise.complete(profile);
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
