package dev.hieplp.telegram.bot.toma.service.impl;

import dev.hieplp.telegram.bot.common.constants.StatusCode;
import dev.hieplp.telegram.bot.common.exception.NotFoundException;
import dev.hieplp.telegram.bot.common.service.ConfigService;
import dev.hieplp.telegram.bot.common.service.impl.ConfigServiceImpl;
import dev.hieplp.telegram.bot.common.util.RandomUtil;
import dev.hieplp.telegram.bot.common.util.ThreadUtil;
import dev.hieplp.telegram.bot.common.util.TimeUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.toma.config.Profile;
import dev.hieplp.telegram.bot.toma.service.TomaService;
import dev.hieplp.telegram.bot.toma.util.TomaUtil;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;

import static dev.hieplp.telegram.bot.toma.verticle.TomaVerticle.PROFILES;


@Slf4j
public class TomaServiceImpl implements TomaService {

    private static final String HOST = "https://api-web.tomarket.ai/tomarket-game/v1";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private static final String R_INIT_DATA = "init_data";
    private static final String R_INVITE_CODE = "invite_code";
    private static final String R_ACCESS_TOKEN = "access_token";
    private static final String R_DAILY = "daily";
    private static final String R_NEXT_CHECK_TS = "next_check_ts";
    private static final String R_FARMING = "farming";
    private static final String R_END_AT = "end_at";
    private static final String R_GAME_ID = "game_id";
    private static final String R_PLAY_PASSES = "play_passes";
    private static final String R_POINTS = "points";
    private static final String R_STATUS = "status";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private static final String DEFAULT_INVITE_CODE = "00001GvF";
    private static final String DEFAULT_GAME_ID = "fa873d13-d831-4d6f-8aee-9cff7a1d0db1";
    private static final String DEFAULT_FARMING_GAME_ID = "53b22103-c7ff-413d-bc63-20f6fb806a07";
    private static final String DEFAULT_PLAY_GAME_ID = "59bcd12e-04e2-404c-a172-311a0084587d";

    private static final Integer MIN_GAME_POINTS = 300;
    private static final Integer MAX_GAME_POINTS = 350;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private final Vertx vertx;

    private final ConfigService configService = new ConfigServiceImpl();

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public TomaServiceImpl(Vertx vertx) {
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

    @Override
    public Future<Profile> login(String id) {
        log.info("Login profile: {}", id);

        final var profile = getProfile(id);

        if (profile.isAccessTokenValid()) {
            log.info("Access token is still valid for profile: {}. Skip login", id);
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {

            final var req = new JsonObject();
            req.put(R_INIT_DATA, profile.getQueryId());
            req.put(R_INVITE_CODE, DEFAULT_INVITE_CODE);

            final var headers = TomaUtil.getHeaders(req);

            WebUtil.post(vertx, HOST + "/user/login", profile, headers, req)
                    .onSuccess(buffer -> {
                        log.info("Login response: {}", buffer);

                        // Check if login failed
                        var payload = buffer.toJsonObject();
                        if (StatusCode.BAD_REQUEST.equals(payload.getInteger(R_STATUS))) {
                            log.warn("Login failed for profile: {}", id);
                            PROFILES.remove(id);
                            return;
                        }

                        // Save access token
                        final var data = TomaUtil.toData(buffer);
                        profile
                                // By default, the access token lasts for 1 month
                                .setAccessToken(data.getString(R_ACCESS_TOKEN))
                                .setAccessExpiredAt(System.currentTimeMillis() + Duration.ofDays(30).toMillis());

                        //
                        this.save(profile);

                        //
                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Login failed", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    @Override
    public Future<Profile> getBalance(Profile profile) {
        log.info("Get balance profile: {}", profile.getId());
        return Future.future(promise -> {
            var payload = new JsonObject();
            var headers = TomaUtil.getHeaders(profile, payload);
            WebUtil.post(vertx, HOST + "/user/balance", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.info("Get balance response: {}", buffer);
                        final var data = TomaUtil.toData(buffer);

                        //
                        profile
                                .setPlayPasses(getPlayPasses(data))
                                .setNextCheckinAt(getNextCheckin(data))
                                .setNextClaimedAt(getNextClaimedAt(data));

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
    public void claimFarming(String id) {
        log.info("Claim profile: {}", id);

        //
        var profile = Future.await(this.login(id));

        //
        if (profile.cannotClaim()) {
            log.info("Cannot claim for profile: {}. Current timestamp: {}, next claimed timestamp: {}", id, System.currentTimeMillis(), profile.getNextClaimedAt());
            return;
        }

        //
        profile = Future.await(this.getBalance(profile));

        //
        if (profile.getNextClaimedAt() != -1) {
            Future.await(this.endFarming(profile)
                    .onSuccess(res -> log.debug("End farming successfully: {}", res))
                    .onFailure(throwable -> log.error("End farming failed", throwable)));
        }

        //
        this.startFarming(profile)
                .onSuccess(res -> log.debug("Start farming successfully: {}", res))
                .onFailure(throwable -> log.error("Start farming failed", throwable));
    }

    @Override
    public Future<Void> startFarming(Profile profile) {
        log.info("Start farming profile: {}", profile.getId());
        return Future.future(promise -> {
            //
            var req = new JsonObject();
            req.put(R_GAME_ID, DEFAULT_FARMING_GAME_ID);

            //
            var headers = TomaUtil.getHeaders(profile, req);

            //
            WebUtil.post(vertx, HOST + "/farm/start", profile, headers, req)
                    .onSuccess(buffer -> {
                        log.info("Start farming response: {}", buffer);
                        var data = TomaUtil.toData(buffer);

                        //
                        var nextClaimed = TimeUtil.toMillis(data.getLong(R_END_AT, 0L));
                        profile.setNextClaimedAt(nextClaimed);

                        //
                        this.save(profile);

                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> endFarming(Profile profile) {
        log.info("End farming profile: {}", profile.getId());
        return Future.future(promise -> {
            //
            var req = new JsonObject();
            req.put(R_GAME_ID, DEFAULT_FARMING_GAME_ID);

            //
            var headers = TomaUtil.getHeaders(profile, req);

            //
            WebUtil.post(vertx, HOST + "/farm/claim", profile, headers, req)
                    .onSuccess(buffer -> {
                        log.info("End farming response: {}", buffer);
                        var data = TomaUtil.toData(buffer);

                        //
                        var nextClaimed = TimeUtil.toMillis(data.getLong(R_END_AT, 0L));
                        profile.setNextClaimedAt(nextClaimed);

                        //
                        this.save(profile);

                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void claimCheckin(String id) {
        log.info("Claim checkin profile: {}", id);

        //
        var profile = Future.await(this.login(id));

        //
        if (profile.cannotCheckin()) {
            log.warn("Cannot checkin for profile: {}. Current timestamp: {}, next checkin timestamp: {}", id, System.currentTimeMillis(), profile.getNextCheckinAt());
            return;
        }

        //
        profile = Future.await(this.getBalance(profile));

        //
        this.claimCheckin(profile)
                .onSuccess(res -> log.debug("Claim checkin successfully: {}", res))
                .onFailure(throwable -> log.error("Claim checkin failed", throwable));
    }

    @Override
    public Future<Void> claimCheckin(Profile profile) {
        log.info("Checkin profile: {}", profile.getId());
        return Future.future(promise -> {
            //
            var req = new JsonObject();
            req.put(R_GAME_ID, DEFAULT_GAME_ID);

            //
            var headers = TomaUtil.getHeaders(profile, req);

            //
            WebUtil.post(vertx, HOST + "/daily/claim", profile, headers, req)
                    .onSuccess(buffer -> {
                        log.info("Claim checkin response: {}", buffer);
                        var data = TomaUtil.toData(buffer);

                        //
                        var nextCheckin = TimeUtil.toMillis(data.getLong(R_NEXT_CHECK_TS, 0L));
                        profile.setNextCheckinAt(nextCheckin);

                        //
                        this.save(profile);

                        //
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public void playGame(String id) {
        log.info("Play game profile: {}", id);

        //
        var profile = Future.await(this.login(id));

        //
        profile = Future.await(this.getBalance(profile));

        //
        if (profile.cannotPlay()) {
            log.info("Cannot play game for profile: {}. Because the play passes are not enough", id);
            return;
        }

        //
        for (var i = 0; i < profile.getPlayPasses(); i++) {
            // Start the game
            Future.await(this.startGame(profile));

            // Wait for 30 seconds to end the game
            ThreadUtil.sleep(Duration.ofSeconds(30).toMillis());

            // End the game
            Future.await(this.endGame(profile));

            // Wait for 5 seconds to play the next game
            ThreadUtil.sleep(Duration.ofSeconds(5).toMillis());
        }

        // Update the profile after playing all games
        profile.setPlayPasses(0);
        this.save(profile);
        log.info("All games have been played for profile: {}", id);
    }

    @Override
    public Future<Void> startGame(Profile profile) {
        log.info("Start game profile: {}", profile.getId());
        return Future.future(promise -> {
            //
            var req = new JsonObject();
            req.put(R_GAME_ID, DEFAULT_PLAY_GAME_ID);

            //
            var headers = TomaUtil.getHeaders(profile, req);

            //
            WebUtil.post(vertx, HOST + "/game/play", profile, headers, req)
                    .onSuccess(buffer -> {
                        log.info("Start game response: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> endGame(Profile profile) {
        log.info("End game profile: {}", profile.getId());
        return Future.future(promise -> {
            //
            var req = new JsonObject();
            req.put(R_GAME_ID, DEFAULT_PLAY_GAME_ID);
            req.put(R_POINTS, RandomUtil.randomInt(MIN_GAME_POINTS, MAX_GAME_POINTS));

            //
            var headers = TomaUtil.getHeaders(profile, req);

            //
            WebUtil.post(vertx, HOST + "/game/claim", profile, headers, req)
                    .onSuccess(buffer -> {
                        log.info("End game response: {}", buffer);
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

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private Long getNextCheckin(JsonObject data) {
        if (!data.containsKey(R_DAILY)) {
            return -1L;
        }
        var daily = data.getJsonObject(R_DAILY);
        return TimeUtil.toMillis(daily.getLong(R_NEXT_CHECK_TS, 0L));
    }


    private Long getNextClaimedAt(JsonObject data) {
        if (!data.containsKey(R_FARMING)) {
            return -1L;
        }
        var farming = data.getJsonObject(R_FARMING);
        return TimeUtil.toMillis(farming.getLong(R_END_AT, 0L));
    }

    private Integer getPlayPasses(JsonObject data) {
        return data.getInteger(R_PLAY_PASSES, 0);
    }
}
