//package dev.hieplp.telegram.bot.toma.service.impl;
//
//import dev.hieplp.telegram.bot.common.exception.NotFoundException;
//import dev.hieplp.telegram.bot.common.util.RandomUserAgent;
//import dev.hieplp.telegram.bot.common.util.RandomUtil;
//import dev.hieplp.telegram.bot.common.util.TimeUtil;
//import dev.hieplp.telegram.bot.common.util.WebUtil;
//import dev.hieplp.telegram.bot.toma.config.Profile;
//import dev.hieplp.telegram.bot.toma.service.TomaService;
//import io.vertx.core.Future;
//import io.vertx.core.MultiMap;
//import io.vertx.core.Vertx;
//import io.vertx.core.buffer.Buffer;
//import io.vertx.core.json.JsonObject;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.lang3.ObjectUtils;
//
//import java.time.Duration;
//import java.util.List;
//
//import static dev.hieplp.telegram.bot.toma.verticle.TomaVerticle.PROFILES;
//
//
//@Slf4j
//public class TomaServiceImpl1 implements TomaService {
//
//    private static final String HOST = "https://api-web.tomarket.ai/tomarket-game/v1";
//
//    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
//    private static final String R_DATA = "data";
//    private static final String R_INIT_DATA = "init_data";
//    private static final String R_INVITE_CODE = "invite_code";
//    private static final String R_ACCESS_TOKEN = "access_token";
//    private static final String R_DAILY = "daily";
//    private static final String R_NEXT_CHECK_TS = "next_check_ts";
//    private static final String R_FARMING = "farming";
//    private static final String R_END_AT = "end_at";
//    private static final String R_GAME_ID = "game_id";
//    private static final String R_PLAY_PASSES = "play_passes";
//    private static final String R_POINTS = "points";
//
//    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
//    private static final String DEFAULT_INVITE_CODE = "00001GvF";
//    private static final Long DEFAULT_ACCESS_TOKEN_LIFETIME = Duration.ofDays(15).toMillis();
//    private static final String DEFAULT_GAME_ID = "fa873d13-d831-4d6f-8aee-9cff7a1d0db1";
//    private static final String DEFAULT_FARMING_GAME_ID = "53b22103-c7ff-413d-bc63-20f6fb806a07";
//    private static final String DEFAULT_PLAY_GAME_ID = "59bcd12e-04e2-404c-a172-311a0084587d";
//
//    private static final Integer MIN_GAME_POINTS = 300;
//    private static final Integer MAX_GAME_POINTS = 350;
//
//    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
//    private final Vertx vertx;
//
//    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
//
//    public TomaServiceImpl1(Vertx vertx) {
//        this.vertx = vertx;
//    }
//
//    @Override
//    public void register(List<Profile> profiles) {
//        log.info("Register profiles: {}", profiles.size());
//        log.debug("Register profiles: {}", profiles);
//        profiles.forEach(profile -> {
//            log.debug("Register profile: {}", profile);
//
//            if (ObjectUtils.isEmpty(profile.getQueryId())) {
//                return;
//            }
//
//            PROFILES.put(profile.getId(), profile);
//        });
//        log.debug("Registered profiles: {}", PROFILES);
//    }
//
//    @Override
//    public Future<Profile> login(String id) {
//        log.info("Login profile: {}", id);
//
//        final var profile = getProfile(id);
//
//        if (profile.isAccessTokenValid()) {
//            log.info("Access token is still valid for profile: {}. Skip login", id);
//            return Future.succeededFuture(profile);
//        }
//
//        return Future.future(promise -> {
//
//            final var req = new JsonObject();
//            req.put(R_INIT_DATA, profile.getQueryId());
//            req.put(R_INVITE_CODE, DEFAULT_INVITE_CODE);
//
//            final var headers = getHeaders(req);
//
//            WebUtil.post(vertx, HOST + "/user/login", profile, headers, req)
//                    .onSuccess(buffer -> {
//                        log.info("Login response: {}", buffer);
//
//                        final var data = getData(buffer);
//                        profile
//                                // By default, the access token lasts for 1 month
//                                // But we need to refresh it every 15 days to avoid being logged out
//                                .setAccessToken(data.getString(R_ACCESS_TOKEN))
//                                .setAccessExpiredAt(System.currentTimeMillis() + DEFAULT_ACCESS_TOKEN_LIFETIME);
//
//                        saveProfile(id, profile);
//                        promise.complete(profile);
//                    })
//                    .onFailure(throwable -> {
//                        log.error("Login failed", throwable);
//                        promise.fail(throwable);
//                    });
//        });
//    }
//
//    @Override
//    public Future<Profile> getBalance(String id) {
//        log.info("Get balance profile: {}", id);
//        final var profile = getProfile(id);
//        return Future.future(promise -> {
//            var headers = getHeaders(profile);
//            WebUtil.get(vertx, HOST + "/user/balance", profile, headers)
//                    .onSuccess(buffer -> {
//                        log.info("Get balance response: {}", buffer);
//                        final var data = getData(buffer);
//                        profile
//                                .setNextCheckinAt(getNextCheckin(data))
//                                .setNextClaimedAt(getNextClaimedAt(data));
//                        saveProfile(id, profile);
//                        promise.complete(profile);
//                    })
//                    .onFailure(throwable -> {
//                        log.error("Get balance failed", throwable);
//                        promise.fail(throwable);
//                    });
//        });
//    }
//
//    @Override
//    public Future<Profile> getAuthBalance(String id) {
//        log.info("Get auth balance profile: {}", id);
//        Future.future(promise -> {
//            login(id)
//                    .onSuccess(loginRes -> {
//                        log.debug("Login successfully: {}", loginRes);
//                        promise.complete(getBalance(id));
//                    })
//                    .onFailure(throwable -> log.error("Claim failed", throwable));
//        });
//    }
//
//    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
//    @Override
//    public void claim(String id) {
//        log.info("Claim profile: {}", id);
//        login(id)
//                .onSuccess(loginRes -> {
//                    log.debug("Login successfully: {}", loginRes);
//                    getBalance(id)
//                            .onSuccess(balanceRes -> {
//                                log.debug("Get balance successfully: {}", balanceRes);
//
//                                if (balanceRes.canCheckin()) {
//                                    checkin(id)
//                                            .onSuccess(checkinRes -> log.debug("Checkin successfully: {}", checkinRes))
//                                            .onFailure(throwable -> log.error("Checkin failed", throwable));
//                                }
//
//                                if (balanceRes.getNextClaimedAt() == -1) {
//                                    startFarming(id)
//                                            .onSuccess(startFarmingRes -> log.debug("Start farming successfully: {}", startFarmingRes))
//                                            .onFailure(throwable -> log.error("Start farming failed", throwable));
//                                } else if (balanceRes.canClaim()) {
//                                    endFarming(id)
//                                            .onSuccess(endFarmingRes -> {
//                                                log.debug("End farming successfully: {}", endFarmingRes);
//                                                startFarming(id)
//                                                        .onSuccess(startFarmingRes -> log.debug("Start farming successfully: {} after end farming", startFarmingRes))
//                                                        .onFailure(throwable -> log.error("Start farming failed", throwable));
//                                            })
//                                            .onFailure(throwable -> log.error("End farming failed", throwable));
//                                }
//                            })
//                            .onFailure(throwable -> log.error("Get balance failed", throwable));
//                })
//                .onFailure(throwable -> log.error("Claim failed", throwable));
//    }
//
//    @Override
//    public Future<Profile> startFarming(String id) {
//        log.info("Start farming profile: {}", id);
//        final var profile = getProfile(id);
//        return Future.future(promise -> {
//
//            final var req = new JsonObject();
//            req.put(R_GAME_ID, DEFAULT_FARMING_GAME_ID);
//
//            final var headers = getHeaders(profile, req);
//
//            WebUtil.post(vertx, HOST + "/farm/start", profile, headers, req)
//                    .onSuccess(buffer -> {
//                        log.info("Start farming response: {}", buffer);
//                        var data = getData(buffer);
//                        var nextClaimed = TimeUtil.toMillis(data.getLong(R_END_AT, 0L));
//                        profile.setNextClaimedAt(nextClaimed);
//                        promise.complete(profile);
//                    })
//                    .onFailure(throwable -> {
//                        log.error("Start farming failed", throwable);
//                        promise.fail(throwable);
//                    });
//        });
//    }
//
//    @Override
//    public Future<Profile> endFarming(String id) {
//        log.info("End farming profile: {}", id);
//        final var profile = getProfile(id);
//        Future.future(promise -> {
//
//            final var req = new JsonObject();
//            req.put(R_GAME_ID, DEFAULT_FARMING_GAME_ID);
//
//            final var headers = getHeaders(profile, req);
//
//            WebUtil.post(vertx, HOST + "/farm/claim", profile, headers, req)
//                    .onSuccess(buffer -> {
//                        log.info("End farming response: {}", buffer);
//                        var data = getData(buffer);
//                        var nextClaimed = TimeUtil.toMillis(data.getLong(R_END_AT, 0L));
//                        profile.setNextClaimedAt(nextClaimed);
//                        promise.complete(profile);
//                    })
//                    .onFailure(throwable -> {
//                        log.error("End farming failed", throwable);
//                        promise.fail(throwable);
//                    });
//        });
//        return null;
//    }
//
//    @Override
//    public Future<Profile> checkin(String id) {
//        log.info("Checkin profile: {}", id);
//
//        final var profile = getProfile(id);
//
//        if (profile.cannotCheckin()) {
//            log.info("Cannot checkin for profile: {}. Because the next checkin time is not reached yet", id);
//            log.debug("Current timestamp: {}, next checkin timestamp: {}", System.currentTimeMillis(), profile.getNextCheckinAt());
//            return Future.succeededFuture(profile);
//        }
//
//        return Future.future(promise -> {
//
//            final var req = new JsonObject();
//            req.put(R_GAME_ID, DEFAULT_GAME_ID);
//
//            final var headers = getHeaders(profile, req);
//
//            WebUtil.post(vertx, HOST + "/daily/claim", profile, headers, req)
//                    .onSuccess(buffer -> {
//                        log.info("Checkin response: {}", buffer);
//                        var data = getData(buffer);
//                        var nextCheckin = TimeUtil.toMillis(data.getLong(R_NEXT_CHECK_TS, 0L));
//                        profile.setNextCheckinAt(nextCheckin);
//                        promise.complete(profile);
//                    })
//                    .onFailure(throwable -> {
//                        log.error("Checkin failed", throwable);
//                        promise.fail(throwable);
//                    });
//        });
//    }
//
//    @Override
//    public void playGame(String id) {
//        log.info("Play game profile: {}", id);
//        login(id)
//                .onSuccess((loginRes) -> {
//                    log.debug("Game login successfully: {}", loginRes);
//
//                    if (loginRes.cannotPlay()) {
//                        log.info("Cannot play game for profile: {}. Because the play passes are not enough", id);
//                        return;
//                    }
//
//                    for (int i = 0; i < loginRes.getPlayPasses(); i++) {
//                        Future.await(
//                                startGame(id)
//                                        .onSuccess((startGameRes) -> {
//                                            log.debug("Start game successfully: {}", startGameRes);
//                                            // Wait for 30 seconds to end the game
//                                            waitSeconds(30);
//                                            // End the game
//                                            endGame(id)
//                                                    .onSuccess((endGameRes) -> log.debug("End game successfully: {}", endGameRes))
//                                                    .onFailure((throwable -> log.error("End game failed", throwable)));
//                                        })
//                                        .onFailure((throwable -> log.error("Start game failed", throwable)))
//                        );
//                        // Wait for 5 seconds to play the next game
//                        waitSeconds(5);
//                    }
//
//                    // Update the profile after playing all games
//                    loginRes.setPlayPasses(0);
//                    saveProfile(id, loginRes);
//                })
//                .onFailure((throwable -> log.error("Play game failed", throwable)));
//    }
//
//    @Override
//    public Future<Void> startGame(String id) {
//        log.info("Start game profile: {}", id);
//        final var profile = getProfile(id);
//        return Future.future(promise -> {
//
//            final var req = new JsonObject();
//            req.put(R_GAME_ID, DEFAULT_PLAY_GAME_ID);
//
//            final var headers = getHeaders(profile, req);
//
//            WebUtil.post(vertx, HOST + "/game/play", profile, headers, req)
//                    .onSuccess(buffer -> {
//                        log.info("Start game response: {}", buffer);
//                        promise.complete();
//                    })
//                    .onFailure(throwable -> {
//                        log.error("Start game failed", throwable);
//                        promise.fail(throwable);
//                    });
//        });
//    }
//
//    @Override
//    public Future<Void> endGame(String id) {
//        log.info("End game profile: {}", id);
//        final var profile = getProfile(id);
//        return Future.future(promise -> {
//
//            final var req = new JsonObject();
//            req.put(R_GAME_ID, DEFAULT_PLAY_GAME_ID);
//            req.put(R_POINTS, RandomUtil.randomInt(MIN_GAME_POINTS, MAX_GAME_POINTS));
//
//            final var headers = getHeaders(profile, req);
//
//            WebUtil.post(vertx, HOST + "/game/claim", profile, headers, req)
//                    .onSuccess(buffer -> {
//                        log.info("End game response: {}", buffer);
//                        promise.complete();
//                    })
//                    .onFailure(throwable -> {
//                        log.error("End game failed", throwable);
//                        promise.fail(throwable);
//                    });
//        });
//    }
//
//    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
//    private Profile getProfile(String id) {
//        if (!PROFILES.containsKey(id)) {
//            throw new NotFoundException(id);
//        }
//        final var profile = PROFILES.get(id);
//        log.debug("Found profile: {}", profile);
//        return profile;
//    }
//
//    private void saveProfile(String id, Profile profile) {
//        PROFILES.put(id, profile);
//        log.debug("Saved profile: {}", profile);
//    }
//
//    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
//    private MultiMap getHeaders() {
//        return MultiMap.caseInsensitiveMultiMap()
//                .add("Accept", "application/json, text/plain, */*")
//                .add("Accept-Language", "en-US,en;q=0.9")
//                .add("Cache-Control", "no-cache")
//                .add("Origin", "https://mini-app.tomarket.ai")
//                .add("Pragma", "no-cache")
//                .add("Priority", "u=1, i")
//                .add("Referer", "https://mini-app.tomarket.ai/")
//                .add("Sec-Ch-Ua", "\"Not/A)Brand\";v=\"8\", \"Chromium\";v=\"126\", \"Google Chrome\";v=\"126\"")
//                .add("Sec-Ch-Ua-Mobile", "?0")
//                .add("Sec-Ch-Ua-Platform", "\"Windows\"")
//                .add("Sec-Fetch-Dest", "empty")
//                .add("Sec-Fetch-Mode", "cors")
//                .add("Sec-Fetch-Site", "same-site")
//                .add("Content-Type", "application/json;charset=UTF-8")
//                .add("User-Agent", RandomUserAgent.getRandomUserAgent());
//    }
//
//    private MultiMap getHeaders(JsonObject payload) {
//        var headers = getHeaders();
//        headers.add("content-length", String.valueOf(payload.encode().length()));
//        return headers;
//    }
//
//    private MultiMap getHeaders(Profile profile) {
//        final var headers = getHeaders();
//        headers.add("Authorization", profile.getAccessToken());
//        return headers;
//    }
//
//    private MultiMap getHeaders(Profile profile, JsonObject payload) {
//        final var headers = getHeaders(payload);
//        headers.add("Authorization", profile.getAccessToken());
//        return headers;
//    }
//
//    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
//    private JsonObject getBody(Buffer buffer) {
//        return new JsonObject(buffer);
//    }
//
//    private JsonObject getData(Buffer buffer) {
//        return getBody(buffer).getJsonObject(R_DATA);
//    }
//
//    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
//
//    private Long getNextCheckin(JsonObject data) {
//        if (!data.containsKey(R_DAILY)) {
//            return -1L;
//        }
//        var daily = data.getJsonObject(R_DAILY);
//        return TimeUtil.toMillis(daily.getLong(R_NEXT_CHECK_TS, 0L));
//    }
//
//
//    private Long getNextClaimedAt(JsonObject data) {
//        if (!data.containsKey(R_FARMING)) {
//            return -1L;
//        }
//        var farming = data.getJsonObject(R_FARMING);
//        return TimeUtil.toMillis(farming.getLong(R_END_AT, 0L));
//    }
//
//    private Integer getPlayPasses(JsonObject data) {
//        return data.getInteger(R_PLAY_PASSES, 0);
//    }
//
//    private void waitSeconds(int seconds) {
//        try {
//            wait(Duration.ofSeconds(seconds).toMillis());
//        } catch (InterruptedException e) {
//            log.error("Wait failed", e);
//        }
//    }
//
//}
