package dev.hieplp.telegram.bot.fintopio.service.impl;

import dev.hieplp.telegram.bot.common.util.DataUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.fintopio.config.MiningInfo;
import dev.hieplp.telegram.bot.fintopio.config.Profile;
import dev.hieplp.telegram.bot.fintopio.service.FintopioService;
import dev.hieplp.telegram.bot.fintopio.util.FintopioUtil;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.List;

import static dev.hieplp.telegram.bot.fintopio.verticle.FintopioVerticle.PROFILES;

@Slf4j
@RequiredArgsConstructor
public class FintopioServiceImpl implements FintopioService {

    private static final String HOST = "https://fintopio-tg.fintopio.com/api";

    private static final String R_TOKEN = "token";
    private static final String R_WEB_APP = "Webapp";

    private static final String R_IS_DAILY_REWARD_CLAIMED = "isDailyRewardClaimed";

    private static final String R_STATE = "state";
    private static final String R_TIMINGS = "timings";
    private static final String R_FINISH = "finish";

    private static final String S_IDLING = "idling";
    private static final String S_FARMING = "farming";

    private final Vertx vertx;

    @Override
    public void register(List<Profile> profiles) {
        log.info("Register profiles: {}", profiles);
        profiles.forEach(this::save);
        log.debug("Registered profiles: {}", PROFILES);
    }

    @Override
    public Future<Profile> login(String id) {
        log.info("Login with id: {}", id);

        var profile = PROFILES.get(id);

        if (profile.isAccessTokenValid()) {
            log.debug("Profile access token is still valid: {}", profile);
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            //
            var headers = FintopioUtil.getHeaders();
            headers.add(R_WEB_APP, "true");

            var url = HOST + "/auth/telegram?" + profile.getQueryId();
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.info("Login success: {}", buffer);

                        //
                        var data = FintopioUtil.toData(buffer);

                        //
                        var token = data.getString(R_TOKEN, "");
                        var expiredAt = System.currentTimeMillis() + Duration.ofDays(1).toMillis();
                        profile.setAccessToken(token);
                        profile.setAccessExpiredAt(expiredAt);

                        //
                        this.save(profile);

                        //
                        promise.complete(profile);
                    });
        });
    }

    @Override
    public Future<Profile> getProfile(Profile profile) {
        log.info("Get profile with id: {}", profile.getId());
        return Future.future(promise -> {
            //
            var headers = FintopioUtil.getHeaders(profile);
            headers.add(R_WEB_APP, "false, true");
            //
            WebUtil.get(vertx, HOST + "/referrals/data", profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get profile successfully: {}", buffer);
                        var data = FintopioUtil.toData(buffer);

                        //
                        var isDailyRewardClaimed = data.getBoolean(R_IS_DAILY_REWARD_CLAIMED, false);
                        if (isDailyRewardClaimed) {
                            log.info("Daily reward is already claimed: {}", profile);
                            profile.setNextCheckinAt(System.currentTimeMillis() + Duration.ofHours(12).toMillis());
                        } else {
                            log.warn("Daily reward is not claimed yet: {}", profile);
                            profile.setNextCheckinAt(System.currentTimeMillis());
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
    public void claim(String id) {
        log.info("Claim reward with id: {}", id);

        var profile = Future.await(this.login(id));

        if (profile.canNotClaim()) {
            log.warn("Can not claim reward: {} and nextClaimAt: {}", profile.getId(), profile.getNextClaimAt());
            return;
        }

        var miningInfo = Future.await(this.getMiningInfo(profile));

        if (miningInfo.getNextClaimAt() != 0 && miningInfo.getNextClaimAt() < System.currentTimeMillis()) {
            Future.await(this.claimMining(profile)
                    .onSuccess(v -> log.info("Claim reward successfully: {}", profile))
                    .onFailure(throwable -> log.error("Claim reward failed: ", throwable)));
        }

        if (!S_IDLING.equals(miningInfo.getState()) && !S_FARMING.equals(miningInfo.getState())) {
            log.warn("Mining state is not idling or farming: {}", miningInfo);
            return;
        }

        if (miningInfo.getNextClaimAt() > System.currentTimeMillis()) {
            log.info("Mining is not ended yet: {}", miningInfo);
            return;
        }

        Future.await(this.startMining(profile)
                .onSuccess(v -> log.info("Start mining successfully: {}", profile))
                .onFailure(throwable -> log.error("Start mining failed: ", throwable)));
    }

    @Override
    public Future<MiningInfo> getMiningInfo(Profile profile) {
        log.info("Get mining info for profile: {}", profile.getId());
        return Future.future(promise -> {
            var headers = FintopioUtil.getHeaders(profile);
            WebUtil.get(vertx, HOST + "/farming/state", profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get mining info successfully: {}", buffer);
                        var data = FintopioUtil.toData(buffer);

                        var state = data.getString(R_STATE);

                        var timings = data.getJsonObject(R_TIMINGS);
                        var finish = DataUtil.nvl(timings.getLong(R_FINISH, 0L), 0L);
                        profile.setNextClaimAt(finish);

                        this.save(profile);


                        promise.complete(MiningInfo.builder()
                                .state(state)
                                .nextClaimAt(finish)
                                .build());
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> claimMining(Profile profile) {
        log.info("Claim mining for profile: {}", profile);
        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            //
            var headers = FintopioUtil.getHeaders(profile, payload);
            //
            WebUtil.post(vertx, HOST + "/farming/claim", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Claim mining successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> startMining(Profile profile) {
        log.info("Start mining for profile: {}", profile.getId());
        return Future.future(promise -> {
            //
            var payload = new JsonObject();

            //
            var headers = FintopioUtil.getHeaders(profile, payload);

            //
            WebUtil.post(vertx, HOST + "/farming/farm", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Start mining successfully: {}", buffer);
                        var data = FintopioUtil.toData(buffer);

                        //
                        var timings = data.getJsonObject(R_TIMINGS);
                        var finish = DataUtil.nvl(timings.getLong(R_FINISH, 0L), 0L);
                        profile.setNextClaimAt(finish);

                        //
                        this.save(profile);

                        //
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public void claimCheckin(String id) {
        log.info("Claim checkin with id: {}", id);

        //
        var profile = Future.await(this.login(id));

        //
        profile = Future.await(this.getProfile(profile));

        //
        if (profile.canNotCheckin()) {
            log.warn("Can not claim checkin: {} and nextCheckinAt: {}", profile.getId(), profile.getNextCheckinAt());
            return;
        }

        //
        this.checkin(profile)
                .onSuccess(v -> log.info("Claim checkin successfully: {}", id))
                .onFailure(throwable -> log.error("Claim checkin failed: {}", id, throwable));
    }

    @Override
    public Future<Void> checkin(Profile profile) {
        log.info("Checkin for profile: {}", profile.getId());
        return Future.future(promise -> {
            //
            var payload = new JsonObject();

            //
            var headers = FintopioUtil.getHeaders(profile, payload);

            //
            WebUtil.post(vertx, HOST + "/daily-checkins", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Checkin successfully: {}", buffer);
                        profile.setNextCheckinAt(System.currentTimeMillis() + Duration.ofDays(1).toMillis());
                        this.save(profile);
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
