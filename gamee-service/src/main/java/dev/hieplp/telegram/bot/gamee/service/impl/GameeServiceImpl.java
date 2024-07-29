package dev.hieplp.telegram.bot.gamee.service.impl;

import dev.hieplp.telegram.bot.common.exception.NotFoundException;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.gamee.config.Profile;
import dev.hieplp.telegram.bot.gamee.model.ActivityModel;
import dev.hieplp.telegram.bot.gamee.service.GameeService;
import io.vertx.core.Future;
import io.vertx.core.MultiMap;
import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import static dev.hieplp.telegram.bot.gamee.verticle.GameeVerticle.*;

@Slf4j
public class GameeServiceImpl implements GameeService {

    private static final String HOST = "https://api.gamee.com/";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private static final String R_JSON_RPC = "jsonrpc";
    private static final String R_ID = "id";
    private static final String R_METHOD = "method";
    private static final String R_PARAMS = "params";
    private static final String R_INIT_DATA = "initData";
    private static final String R_USER = "user";
    private static final String R_RESULT = "result";
    private static final String R_TOKENS = "tokens";
    private static final String R_AUTHENTICATE = "authenticate";
    private static final String R_REFRESH = "refresh";
    private static final String R_MINING_EVENT_ID = "miningEventId";
    private static final String R_MINING_EVENT = "miningEvent";
    private static final String R_MINING_USER = "miningUser";
    private static final String R_MINING_SESSION_ENDED = "miningSessionEnded";
    private static final String R_CODE = "code";
    private static final String R_CURRENT_SESSION_MICRO_TOKEN = "currentSessionMicroToken";
    private static final String R_CURRENT_SPEED_MICRO_TOKEN = "currentSpeedMicroToken";
    private static final String R_CURRENT_SESSION_MICRO_TOKEN_MINED = "currentSessionMicroTokenMined";
    private static final String R_FILTER = "filter";
    private static final String R_OFFSET = "offset";
    private static final String R_LIMIT = "limit";
    private static final String R_PAGINATION = "pagination";
    private static final String R_ACTIVITY_ID = "activityId";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private final Vertx vertx;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public GameeServiceImpl(Vertx vertx) {
        this.vertx = vertx;
    }

    @Override
    public void register(List<Profile> profiles) {
        log.info("Register profiles: {}", profiles.size());
        log.debug("Register profiles: {}", profiles);
        profiles.forEach(profile -> {
            profile.setUuid(UUID.randomUUID().toString());
            PROFILES.put(profile.getId(), profile);
        });
        log.debug("Registered profiles: {}", PROFILES);
    }

    @Override
    public void claim(String id) {
        log.info("Claim profile: {}", id);
        login(id)
                .onSuccess((loginRes) -> {
                    log.debug("Login successfully with response: {}", loginRes);
                    handleMining(id)
                            .onSuccess((miningRes) -> log.debug("Handle mining successfully with response: {}", miningRes))
                            .onFailure(throwable -> log.error("Unknown error when handle mining", throwable));
                })
                .onFailure(throwable -> log.error("Unknown error when login", throwable));
    }

    @Override
    public void claimActivities(String id) {
        log.info("Claim activities profile: {}", id);
        login(id)
                .onSuccess((loginRes) -> {
                    log.debug("Login successfully with response: {}", loginRes);
                    handleClaimActivities(id)
                            .onSuccess((claimRes) -> log.debug("Handle claim activities successfully with response: {}", claimRes))
                            .onFailure(throwable -> log.error("Unknown error when handle claim activities", throwable));
                })
                .onFailure(throwable -> log.error("Unknown error when login", throwable));
    }

    @Override
    public Future<Profile> login(String id) {
        log.info("Login profile: {}", id);

        final var profile = getProfile(id);
        if (profile.isAccessTokenValid()) {
            log.info("Access token is still valid for profile: {}", id);
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {

            var req = new JsonObject();
            req.put(R_JSON_RPC, "2.0");
            req.put(R_ID, "user.authentication.loginUsingTelegram");
            req.put(R_METHOD, "user.authentication.loginUsingTelegram");
            req.put(R_PARAMS, new JsonObject().put(R_INIT_DATA, profile.getQueryId()));

            var headers = getHeaders(profile, req);

            WebUtil.post(vertx, HOST, profile, headers, req)
                    .onSuccess(res -> {
                        log.debug("Login response: {}", res);

                        final var result = getResult(res);

                        final var tokens = result.getJsonObject(R_TOKENS);

                        profile.setAccessToken(tokens.getString(R_AUTHENTICATE));
                        profile.setAccessExpiredAt(Duration.ofHours(1).toMillis()); // 1 hour

                        profile.setRefreshToken(tokens.getString(R_REFRESH));

                        saveProfile(id, profile);

                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Login failed", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    @Override
    public Future<Profile> handleMining(String id) {
        log.info("Handle mining profile: {}", id);

        final var profile = getProfile(id);

        if (profile.cannotClaim()) {
            log.info("Cannot claim for profile: {}. Because nextClaimedAt is not reached yet", id);
            log.debug("Current time: {}, next claimed at: {}", System.currentTimeMillis(), profile.getNextClaimedAt());
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            getMining(id)
                    .onSuccess((miningEvent) -> {
                        log.debug("Get mining successfully with response: {}", miningEvent);
                        final var miningUser = miningEvent.getJsonObject(R_MINING_USER);
                        if (ObjectUtils.isEmpty(miningUser)) {
                            startMining(id)
                                    .onSuccess((startRes) -> {
                                        log.debug("Start mining successfully with response: {}", startRes);
                                        promise.complete(startRes);
                                    })
                                    .onFailure(throwable -> {
                                        log.error("Unknown error when start mining", throwable);
                                        promise.fail(throwable);
                                    });
                        } else {
                            // Update next claimed at
                            profile.setNextClaimedAt(getNextClaimedAt(miningUser));
                            saveProfile(id, profile);

                            var sessionEnd = miningUser.getBoolean(R_MINING_SESSION_ENDED, false);
                            if (!sessionEnd) {
                                log.info("Mining session is not end yet");
                                promise.complete(profile);
                                return;
                            }

                            if (profile.cannotClaim()) {
                                log.info("Cannot claim for profile: {}. Because nextClaimedAt is not reached yet", id);
                                log.debug("Current time: {}, next claimed at: {}", System.currentTimeMillis(), profile.getNextClaimedAt());
                                promise.complete(profile);
                                return;
                            }

                            claimMining(id)
                                    .onSuccess((claimRes) -> {
                                        log.debug("Claim mining successfully with response: {}", claimRes);
                                        promise.complete(claimRes);
                                    })
                                    .onFailure(throwable -> {
                                        log.error("Unknown error when claim mining", throwable);
                                        promise.fail(throwable);
                                    });
                        }
                    })
                    .onFailure(throwable -> {
                        log.error("Unknown error when get mining", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    @Override
    public Future<JsonObject> getMining(String id) {
        log.info("Get mining profile: {}", id);
        final var profile = getProfile(id);
        return Future.future(promise -> {

            var params = new JsonObject();
            params.put(R_MINING_EVENT_ID, MINING_EVENT_ID);
            var req = getBody("miningEvent.get", params);

            var headers = getAuthHeaders(profile, req);

            WebUtil.post(vertx, HOST, profile, headers, req)
                    .onSuccess(res -> {
                        log.debug("Get mining response: {}", res);
                        final var result = getResult(res);
                        final var miningEvent = result.getJsonObject(R_MINING_EVENT);
                        promise.complete(miningEvent);
                    })
                    .onFailure(throwable -> {
                        log.error("Get mining failed", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    @Override
    public Future<Profile> startMining(String id) {
        log.info("Start mining profile: {}", id);
        final var profile = getProfile(id);
        return Future.future(promise -> {

            var params = new JsonObject();
            params.put(R_MINING_EVENT_ID, MINING_EVENT_ID);

            if (Objects.nonNull(MINING_EVENT_CODE)) {
                params.put(R_CODE, MINING_EVENT_CODE);
            }

            var req = getBody("miningEvent.startSession", params);

            var headers = getAuthHeaders(profile, req);

            WebUtil.post(vertx, HOST, profile, headers, req)
                    .onSuccess(res -> {
                        log.debug("Start mining response: {}", res);

                        final var result = getResult(res);
                        final var miningEvent = result.getJsonObject(R_MINING_EVENT);
                        if (miningEvent.containsKey(R_MINING_USER)) {
                            final var miningUser = result.getJsonObject(R_MINING_USER);
                            profile.setNextClaimedAt(getNextClaimedAt(miningUser));
                            saveProfile(id, profile);
                        }

                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Start mining failed", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    @Override
    public Future<Profile> claimMining(String id) {
        log.info("Claim mining profile: {}", id);
        final var profile = getProfile(id);
        return Future.future(promise -> {

            var params = new JsonObject();
            params.put(R_MINING_EVENT_ID, MINING_EVENT_ID);
            var req = getBody("miningEvent.startSession", params);

            var headers = getAuthHeaders(profile, req);

            WebUtil.post(vertx, HOST, profile, headers, req)
                    .onSuccess(res -> {
                        log.debug("Claim mining response: {}", res);
                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Claim mining failed", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    @Override
    public Future<Profile> handleClaimActivities(String id) {
        log.info("Handle claim activities profile: {}", id);
        final var profile = getProfile(id);
        return Future.future(promise -> {
            getActivities(id)
                    .onSuccess(activities -> {
                        for (var activity : activities) {
                            if (activity.getClaimed()) {
                                log.info("Activity: {} is already claimed", activity.getId());
                                continue;
                            }

                            claimActivity(id, activity.getId())
                                    .onSuccess(claimRes -> log.debug("Claim activity successfully with response: {}", claimRes))
                                    .onFailure(throwable -> log.error("Unknown error when claim activity", throwable));
                        }

                        profile.setNextClaimedActivitiesAt(System.currentTimeMillis() + Duration.ofDays(1).toMillis());
                        saveProfile(id, profile);
                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Unknown error when get activities", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    @Override
    public Future<List<ActivityModel>> getActivities(String id) {
        log.info("Get activities profile: {}", id);
        final var profile = getProfile(id);
        return Future.future(promise -> {

            final var params = new JsonObject();
            params.put(R_FILTER, "all");

            final var pagination = new JsonObject();
            pagination.put(R_OFFSET, 0);
            pagination.put(R_LIMIT, 100);
            params.put(R_PAGINATION, pagination);

            final var req = getBody("user.getActivities", params);

            WebUtil.post(vertx, HOST, profile, getAuthHeaders(profile, req), req)
                    .onSuccess(res -> {
                        log.debug("Get activities response: {}", res);

                        final var result = getResult(res);
                        final var activityJArray = result.getJsonArray("activities");
                        final var activities = new ArrayList<ActivityModel>();

                        for (var activityJObj : activityJArray) {
                            final var activity = (JsonObject) activityJObj;

                            var activityId = activity.getString("id");
                            var activityType = activity.getString("type");
                            var isClaimed = activity.getBoolean("isClaimed", false);

                            activities.add(ActivityModel.builder()
                                    .id(activityId)
                                    .type(activityType)
                                    .claimed(isClaimed)
                                    .build());
                        }

                        promise.complete(activities);
                    })
                    .onFailure(throwable -> {
                        log.error("Get activities failed", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    @Override
    public Future<JsonObject> claimActivity(String id, String activityId) {
        log.info("Claim activity profile: {} with activityId: {}", id, activityId);
        final var profile = getProfile(id);
        return Future.future(promise -> {
            final var params = new JsonObject();
            params.put(R_ACTIVITY_ID, activityId);
            final var req = getBody("user.claimActivity", params);
            WebUtil.post(vertx, HOST, profile, getAuthHeaders(profile, req), req)
                    .onSuccess(res -> {
                        log.debug("Claim activity response: {}", res);
                        promise.complete(getResult(res));
                    })
                    .onFailure(throwable -> {
                        log.error("Claim activity failed", throwable);
                        promise.fail(throwable);
                    });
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

    private void saveProfile(String id, Profile profile) {
        PROFILES.put(id, profile);
        log.debug("Saved profile: {}", profile);
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private MultiMap getHeaders() {
        var headers = MultiMap.caseInsensitiveMultiMap();
//        headers.add("Authorization", "Bearer " + accessToken);
        headers.add("Host", "api.gamee.com");
        headers.add("Origin", "https://prizes.gamee.com");
        headers.add("Referer", "https://prizes.gamee.com/");
        headers.add("Content-Type", "text/plain;charset=UTF-8");
        headers.add("User-Agent", "Mozilla/5.0 (Linux; Android 10; Redmi 4A / 5A Build/QQ3A.200805.001; wv) AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0 Chrome/86.0.4240.185 Mobile Safari/537.36");
        headers.add("X-Requested-With", "org.telegram.messenger");
        return headers;
    }

    private MultiMap getHeaders(Profile profile) {
        final var headers = getHeaders();
        headers.add("x-install-uuid", profile.getUuid());
        return headers;
    }

    private MultiMap getHeaders(Profile profile, JsonObject req) {
        var headers = getHeaders(profile);
        headers.add("Content-Length", String.valueOf(req.toBuffer().length()));
        return headers;
    }

    private MultiMap getAuthHeaders(Profile profile, JsonObject req) {
        var headers = getHeaders(profile, req);
        headers.add("Authorization", "Bearer " + profile.getAccessToken());
        return headers;
    }

    private MultiMap getHeaders(Profile profile, String req) {
        var headers = getHeaders(profile);
        headers.add("Content-Length", String.valueOf(req.length()));
        return headers;
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private JsonObject getResult(Buffer buffer) {
        return new JsonObject(buffer.toString()).getJsonObject(R_RESULT);
    }

    private JsonObject getBody(String method, JsonObject params) {
        var body = new JsonObject();
        body.put(R_JSON_RPC, "2.0");
        body.put(R_ID, method);
        body.put(R_METHOD, method);
        body.put(R_PARAMS, params);
        return body;
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private Long getNextClaimedAt(JsonObject miningUser) {
        var currentSessionMicroToken = miningUser.getLong(R_CURRENT_SESSION_MICRO_TOKEN, 0L);
        var currentSessionMicroTokenMined = miningUser.getLong(R_CURRENT_SESSION_MICRO_TOKEN_MINED, 0L);
        var currentSpeedMicroToken = miningUser.getLong(R_CURRENT_SPEED_MICRO_TOKEN, 1L);
        var hours = (double) (currentSessionMicroToken - currentSessionMicroTokenMined) / currentSpeedMicroToken;
        var timeBetween = 60 * 60 * 1000 * hours;
        return System.currentTimeMillis() + (long) timeBetween;
    }
}
