package dev.hieplp.telegram.bot.seed.service.impl;

import dev.hieplp.telegram.bot.common.constants.StatusCode;
import dev.hieplp.telegram.bot.common.model.BaseResponse;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.seed.config.Profile;
import dev.hieplp.telegram.bot.seed.service.SeedService;
import dev.hieplp.telegram.bot.seed.util.SeedUtil;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;

import static dev.hieplp.telegram.bot.seed.verticle.SeedVerticle.PROFILES;

@Slf4j
@RequiredArgsConstructor
public class SeedServiceImpl implements SeedService {

    private static final String HOST = "https://elb.seeddao.org/api/v1";

    private static final String R_NAME = "name";
    private static final String R_UPGRADES = "upgrades";
    private static final String R_UPGRADE_TYPE = "upgrade_type";
    private static final String R_UPGRADE_LEVEL = "upgrade_level";

    private final Vertx vertx;

    @Override
    public void register(List<Profile> profiles) {
        log.info("Register profiles: {}", profiles);
        profiles.forEach(this::save);
        log.debug("Registered profiles: {}", PROFILES);
    }

    @Override
    public Future<Profile> getUserInfo(Profile profile) {
        log.info("Get user info");
        return Future.future(promise -> {
            var headers = SeedUtil.getHeaders(profile);
            WebUtil.get(vertx, HOST + "/profile", profile, headers)
                    .onSuccess(buffer -> {
                        log.info("Get user info successfully with response: {}", buffer);
                        var data = SeedUtil.toData(buffer);

                        //
                        var upgradeMap = new HashMap<String, Integer>();
                        var upgrades = data.getJsonArray(R_UPGRADES);
                        upgrades.forEach(upgrade -> {
                            var json = (JsonObject) upgrade;
                            var type = json.getString(R_UPGRADE_TYPE);
                            var level = json.getInteger(R_UPGRADE_LEVEL);
                            if (upgradeMap.containsKey(type)) {
                                var currentLevel = upgradeMap.get(type);
                                if (level > currentLevel) {
                                    upgradeMap.put(type, level);
                                }
                            } else {
                                upgradeMap.put(type, level);
                            }
                        });
                        profile.setUpgradeMap(upgradeMap);

                        //

                        promise.complete(profile);
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public void claim(String profileId) {
        log.info("Claim profile: {}", profileId);

        var profile = PROFILES.get(profileId);

        if (profile.cannotClaim()) {
            log.warn("Cannot claim profile: {} with nextClaimAt: {}", profile.getId(), profile.getNextClaimAt());
            return;
        }

        var claimStatus = Future.await(this.getClaimStatus(profile));

        if (!claimStatus) {
            log.debug("Claim status is false, cannot claim profile: {}", profile.getId());
            return;
        }

        //
        this.claimFarm(profile)
                .onSuccess(res -> log.info("Claim profile successfully: {}", profile.getId()))
                .onFailure(err -> log.error("Cannot claim profile", err));
    }

    @Override
    public Future<Boolean> getClaimStatus(Profile profile) {
        log.info("Get claim status for profile: {}", profile.getId());
        return Future.future(promise -> {
            var headers = SeedUtil.getHeaders(profile);
            WebUtil.get(vertx, HOST + "/profile/balance", profile, headers)
                    .onSuccess(buffer -> {
                        log.info("Get claim status successfully with response: {}", buffer);
                        promise.complete(true);
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> claimFarm(Profile profile) {
        log.info("Claim farm profile: {}", profile.getId());
        return Future.future(promise -> {
            var payload = new JsonObject();
            var headers = SeedUtil.getHeaders(profile, payload);
            WebUtil.post(vertx, HOST + "/seed/claim", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.info("Claim farm successfully with response: {}", buffer);
                        profile.setNextClaimAt(System.currentTimeMillis() + Duration.ofHours(2).toMillis());
                        this.save(profile);
                        promise.complete();
                    })
                    .onFailure(err -> {
                        log.error("Cannot claim farm", err);
                        var res = new BaseResponse(err.getMessage());
                        if (StatusCode.BAD_REQUEST.equals(res.getStatusCode())) {
                            profile.setNextClaimAt(System.currentTimeMillis() + Duration.ofMinutes(20).toMillis());
                            this.save(profile);
                        }
                        promise.fail(err);
                    });
        });
    }

    @Override
    public void checkin(String profileId) {
        log.info("Checkin profile: {}", profileId);

        var profile = PROFILES.get(profileId);

        //
        if (profile.canCheckin()) {
//            Future.await(this.claimCheckin(profile)
//                    .onSuccess(res -> log.info("Checkin profile successfully: {}", profileId))
//                    .onFailure(err -> log.error("Cannot checkin profile", err)));
        } else {
            log.warn("Cannot checkin profile: {} with nextCheckinAt: {}", profile.getId(), profile.getNextCheckinAt());
        }

        //
        profile = PROFILES.get(profileId);
        if (profile.canStreakCheckin()) {
            this.getCheckinStreak(profile)
                    .onSuccess(list -> {

                    })
                    .onFailure(err -> log.error("Cannot get checkin streak", err));
        } else {
            log.warn("Cannot streak checkin profile: {} with nextStreakCheckinAt: {}", profile.getId(), profile.getNextStreakCheckinAt());
        }

    }

    @Override
    public Future<Void> claimCheckin(Profile profile) {
        log.info("Claim checkin profile: {}", profile.getId());
        return Future.future(promise -> {
            var payload = new JsonObject();
            var headers = SeedUtil.getHeaders(profile, payload);
            WebUtil.post(vertx, HOST + "/login-bonuses", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.info("Claim checkin successfully with response: {}", buffer);
                        profile.setNextCheckinAt(System.currentTimeMillis() + Duration.ofDays(1).toMillis());
                        this.save(profile);
                        promise.complete();
                    })
                    .onFailure(err -> {
                        log.error("Cannot claim checkin", err);
                        var res = new BaseResponse(err.getMessage());
                        if (StatusCode.BAD_REQUEST.equals(res.getStatusCode())) {
                            profile.setNextCheckinAt(System.currentTimeMillis() + Duration.ofHours(8).toMillis());
                            this.save(profile);
                        }
                        promise.fail(err);
                    });
        });
    }

    @Override
    public Future<List<String>> getCheckinStreak(Profile profile) {
        return Future.future(promise -> {
            var headers = SeedUtil.getHeaders(profile);
            WebUtil.get(vertx, HOST + "/streak-reward", profile, headers)
                    .onSuccess(buffer -> {
                        log.info("Get checkin streak successfully with response: {}", buffer);
                        var data = SeedUtil.toData(buffer);
                        var streaks = data.getJsonArray("streaks");
                        var list = streaks.getList();
                        promise.complete(list);
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> claimCheckinStreak(Profile profile) {
        return null;
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private void save(Profile profile) {
        PROFILES.put(profile.getId(), profile);
        log.debug("Saved profile: {}", profile);
    }

}
