package dev.hieplp.telegram.bot.clayton.service.impl;

import dev.hieplp.telegram.bot.clayton.config.Profile;
import dev.hieplp.telegram.bot.clayton.service.ClaytonService;
import dev.hieplp.telegram.bot.clayton.util.ClaytonUtil;
import dev.hieplp.telegram.bot.common.constants.StatusCode;
import dev.hieplp.telegram.bot.common.exception.NotFoundException;
import dev.hieplp.telegram.bot.common.model.BaseResponse;
import dev.hieplp.telegram.bot.common.service.ConfigService;
import dev.hieplp.telegram.bot.common.service.impl.ConfigServiceImpl;
import dev.hieplp.telegram.bot.common.util.ThreadUtil;
import dev.hieplp.telegram.bot.common.util.TimeUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;

import static dev.hieplp.telegram.bot.clayton.verticle.ClaytonVerticle.PROFILES;


@Slf4j
public class ClaytonServiceImpl implements ClaytonService {

    private static final String HOST = "https://tonclayton.fun/api";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private static final String R_DAILY_REWARD = "dailyReward";
    private static final String R_CAN_CLAIM_TODAY = "can_claim_today";

    private static final String R_USER = "user";
    private static final String R_START_TIME = "start_time";
    private static final String R_ACTIVE_FARM = "active_farm";
    private static final String R_DAILY_ATTEMPTS = "daily_attempts";
    private static final String R_TOKENS = "tokens";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private final Vertx vertx;

    private final ConfigService configService = new ConfigServiceImpl();

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public ClaytonServiceImpl(Vertx vertx) {
        this.vertx = vertx;
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void register(String gameId) {
        log.info("Register game: {}", gameId);
        var config = Future.await(configService.getConfig(vertx, gameId));
        config.getProfiles().forEach(baseProfile -> {
            if (PROFILES.containsKey(baseProfile.getId())) {
                log.info("Profile: {} already registered", baseProfile.getId());
                if (baseProfile.getQueryId().equalsIgnoreCase(PROFILES.get(baseProfile.getId()).getQueryId())) {
                    log.info("Profile: {} already registered with same query id", baseProfile.getId());
                } else {
                    log.warn("Profile: {} already registered with different query id", baseProfile.getId());
                    var profile = PROFILES.get(baseProfile.getId());
                    profile.setQueryId(baseProfile.getQueryId());
                    profile.setAccessExpiredAt(0L);
                    this.save(profile);
                }
            } else {
                var profile = new Profile(baseProfile);
                PROFILES.put(profile.getId(), profile);
            }
        });
        log.debug("Profiles: {}", PROFILES);
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public Future<Profile> login(String id, boolean isClaim) {
        log.info("Get user info: {}", id);

        //
        var profile = this.getProfile(id);

        if (isClaim && profile.canNotClaim()) {
            log.info("Don't need to login for profile: {}, nextClaimedAt: {}", id, profile.getNextClaimedAt());
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            //
            var req = new JsonObject();
            //
            var headers = ClaytonUtil.getHeaders(profile, req);
            //
            WebUtil.post(vertx, HOST + "/user/login", profile, headers, req)
                    .onSuccess(buffer -> {
                        log.debug("Get user info successfully: {}", buffer);

                        var data = ClaytonUtil.toData(buffer);

                        var dailyReward = data.getJsonObject(R_DAILY_REWARD);
                        var canClaimToday = dailyReward.getBoolean(R_CAN_CLAIM_TODAY, false);
                        if (canClaimToday) {
                            profile.setNextCheckinAt(0L);
                        } else {
                            profile.setNextCheckinAt(System.currentTimeMillis() + Duration.ofHours(1).toMillis());
                        }

                        //
                        var user = data.getJsonObject(R_USER);

                        // Start time
                        if (isClaim) {
                            var startTimeStr = user.getString(R_START_TIME);
                            var startTime = TimeUtil.toMillis(startTimeStr);
                            profile.setNextClaimedAt(startTime + Duration.ofHours(6).toMillis());
                            profile.setActiveFarming(user.getBoolean(R_ACTIVE_FARM, false));
                        }

                        //
                        profile.setTickets(user.getInteger(R_DAILY_ATTEMPTS, 0));

                        //
                        this.save(profile);

                        //
                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Error while getting user info", throwable);

                        var res = new BaseResponse(throwable.getMessage());
                        if (StatusCode.UNAUTHORIZED.equals(res.getStatusCode())) {
                            log.warn("Remove profile: {} because of unauthorized", id);
                            PROFILES.remove(id);
                        }

                        promise.fail(throwable);
                    });
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void claim(String id) {
        log.info("Claim profile: {}", id);

        //
        var profile = Future.await(this.login(id, true));

        //
        if (profile.canNotClaim()) {
            log.warn("It's not time to claim for profile: {}, nextClaimedAt: {}", id, profile.getNextClaimedAt());
            return;
        }

        // Claim farming
        if (profile.getActiveFarming()) {
            Future.await(this.claimFarming(profile)
                    .onSuccess(v -> log.info("Claim farming successfully for profile: {}", profile.getId()))
                    .onFailure(throwable -> log.error("Claim farming failed for profile: {}", profile.getId(), throwable)));
        }

        // Start farming
        Future.await(this.startFarming(profile)
                .onSuccess(v -> log.info("Start farming successfully for profile: {}", profile.getId()))
                .onFailure(throwable -> log.error("Start farming failed for profile: {}", profile.getId(), throwable)));
    }

    @Override
    public Future<Void> claimFarming(Profile profile) {
        log.info("Claim farming with profile: {}", profile.getId());
        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            //
            var headers = ClaytonUtil.getHeaders(profile, payload);
            //
            WebUtil.post(vertx, HOST + "/user/claim", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Claim farming successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> startFarming(Profile profile) {
        log.info("Start farming with profile: {}", profile.getId());
        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            //
            var headers = ClaytonUtil.getHeaders(profile, payload);
            //
            WebUtil.post(vertx, HOST + "/user/start", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Start farming successfully: {}", buffer);
                        profile.setActiveFarming(true);
                        profile.setNextClaimedAt(System.currentTimeMillis() + Duration.ofHours(6).toMillis());
                        this.save(profile);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void checkin(String id) {
        log.info("Checkin profile: {}", id);

        var profile = Future.await(this.login(id, false));

        if (profile.canNotCheckin()) {
            log.warn("It's not time to checkin for profile: {}, nextCheckinAt: {}", id, profile.getNextCheckinAt());
            return;
        }

        Future.await(this.claimCheckin(profile));
    }

    @Override
    public Future<Void> claimCheckin(Profile profile) {
        log.info("Claim checkin with profile: {}", profile.getId());
        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            //
            var headers = ClaytonUtil.getHeaders(profile, payload);
            //
            WebUtil.post(vertx, HOST + "/user/daily-claim", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Claim checkin successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void playGame512(String id) {
        log.info("Play game 512 with profile: {}", id);

        var profile = Future.await(this.login(id, false));

        if (profile.getTickets() < 1) {
            log.warn("Not enough tickets to play game 512 for profile: {}", id);
            return;
        }

        for (var i = 0; i < profile.getTickets(); i++) {
            log.debug("{}. Play game 512 with profile: {}", i, id);

            // Start game
            Future.await(this.startGame512(profile));

            // Process game
            var tile = 2;
            for (int j = 0; j < 8; j++) {
                tile *= 2;
                Future.await(this.saveGame512(profile, tile));
                ThreadUtil.sleep(10);
            }

            // End game
            Future.await(this.endGame512(profile));

            //
            log.debug("{}. Play game 512 successfully with profile: {}", i, id);
            ThreadUtil.sleep(10);
        }

        log.info("Play total {} games 512 successfully with profile: {}", profile.getTickets(), id);
        profile.setTickets(0);
        this.save(profile);
    }

    @Override
    public Future<Void> startGame512(Profile profile) {
        log.info("Start game 512 with profile: {}", profile.getId());
        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            //
            var headers = ClaytonUtil.getHeaders(profile, payload);
            //
            WebUtil.post(vertx, HOST + "/game/start", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Start game 512 successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> saveGame512(Profile profile, int maxTile) {
        log.info("Save game 512 with profile: {} and maxTile: {}", profile.getId(), maxTile);
        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            payload.put("maxTile", maxTile);
            //
            var headers = ClaytonUtil.getHeaders(profile, payload);
            //
            WebUtil.post(vertx, HOST + "/game/save-tile", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Save game 512 successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> endGame512(Profile profile) {
        log.info("End game 512 with profile: {}", profile.getId());
        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            //
            var headers = ClaytonUtil.getHeaders(profile, payload);
            //
            WebUtil.post(vertx, HOST + "/game/over", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("End game 512 successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private Profile getProfile(String id) {
        if (!PROFILES.containsKey(id)) {
            throw new NotFoundException(id);
        }
        final var profile = PROFILES.get(id);
        log.debug("Found profile: {}", profile);
        return profile;
    }

    private void save(Profile profile) {
        PROFILES.put(profile.getId(), profile);
        log.debug("Saved profile: {}", profile);
    }

}
