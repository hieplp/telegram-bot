package dev.hieplp.telegram.bot.cexp.service.impl;

import dev.hieplp.telegram.bot.cexp.config.Profile;
import dev.hieplp.telegram.bot.cexp.config.Task;
import dev.hieplp.telegram.bot.cexp.service.CexpService;
import dev.hieplp.telegram.bot.common.constants.StatusCode;
import dev.hieplp.telegram.bot.common.exception.NotFoundException;
import dev.hieplp.telegram.bot.common.model.BaseResponse;
import dev.hieplp.telegram.bot.common.util.RandomUserAgent;
import dev.hieplp.telegram.bot.common.util.TelegramUtil;
import dev.hieplp.telegram.bot.common.util.TimeUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import io.vertx.core.Future;
import io.vertx.core.MultiMap;
import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;

import java.time.Duration;
import java.util.List;

import static dev.hieplp.telegram.bot.cexp.verticle.CexpVerticle.PROFILES;


@Slf4j
public class CexpServiceImpl implements CexpService {

    private static final String HOST = "https://cexp.cex.io/api";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private static final String R_DEV_AUTH_DATA = "devAuthData";
    private static final String R_AUTH_DATA = "authData";
    private static final String R_PLATFORM = "platform";
    private static final String R_DATA = "data";
    private static final String R_FARM_STARTED_AT = "farmStartedAt";
    private static final String R_REASON = "reason";
    private static final String R_ID = "id";
    private static final String R_AVAILABLE_TAPS = "availableTaps";
    private static final String R_TAPS = "taps";
    private static final String R_TASKS = "tasks";
    private static final String R_STATE = "state";
    private static final String R_PRIORITY = "priority";
    private static final String R_TYPE = "type";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private static final int IGNORED_PRIORITY = 13;
    private static final String S_CLAIMED = "Claimed";
    private static final String S_READY_TO_CHECK = "ReadyToCheck";
    private static final String S_NONE = "None";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private final Vertx vertx;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public CexpServiceImpl(Vertx vertx) {
        this.vertx = vertx;
    }

    @Override
    public void register(List<Profile> profiles) {
        log.info("Register profiles: {}", profiles.size());
        log.debug("Register profiles: {}", profiles);
        profiles.forEach(profile -> {
            log.debug("Register profile: {}", profile);

            final var userData = TelegramUtil.parseQueryId(profile.getQueryId());
            if (ObjectUtils.isEmpty(userData)) {
                log.error("Failed to register profile: {}. Because queryId is invalid", profile);
                return;
            }

            final var user = new JsonObject(userData);
            profile.setDevAuthData(user.getString(R_ID));

            PROFILES.put(profile.getId(), profile);
        });
        log.debug("Registered profiles: {}", PROFILES);
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    @Override
    public void claim(String id) {
        log.info("Claim profile: {}", id);
        getUserInfo(id)
                .onSuccess(profile -> {
                    log.debug("Get user information successfully: {}", profile);

                    claimFarming(id)
                            .onSuccess(claimRes -> {
                                log.debug("Claim farming successfully: {}", claimRes);
                                startFarming(id)
                                        .onSuccess(startRes -> log.debug("Start farming successfully: {}", startRes))
                                        .onFailure(throwable -> log.error("Error while starting farming", throwable));
                            })
                            .onFailure(throwable -> log.error("Error while claiming farming", throwable));

                    claimTaps(id)
                            .onSuccess(claimRes -> log.debug("Claim taps successfully: {}", claimRes))
                            .onFailure(throwable -> log.error("Error while claiming taps", throwable));
                })
                .onFailure(throwable -> log.error("Error while claiming farming", throwable));
    }

    @Override
    public Future<Profile> claimFarming(String id) {
        log.info("Claim farming for profile: {}", id);

        final var profile = getProfile(id);

        if (profile.getNextClaimedAt().equals(0L)) {
            log.info("Can not claim farming for profile: {}. Because farming session is not started", id);
            return Future.succeededFuture(profile);
        }

        if (profile.canNotClaim()) {
            log.info("Can not claim farming for profile: {}. Because it is not time to claim", id);
            log.debug("Current time: {}, Next claimed at: {}", System.currentTimeMillis(), profile.getNextClaimedAt());
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            var req = getEmptyAuthBody(profile);
            var headers = getHeaders(req);
            WebUtil.post(vertx, HOST + "/claimFarm", profile, headers, req)
                    .onSuccess(buffer -> {
                        log.debug("Claim farming successfully: {}", buffer);
                        final var data = getData(buffer);
                        profile.setNextClaimedAt(getNextClaimedAt(data, profile.getNextClaimedAt()));
                        profile.setAvailableTaps(getAvailableTaps(data));
                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Error while claiming farming", throwable);

                        final var message = throwable.getMessage();
                        final var response = new BaseResponse(message);
                        if (StatusCode.INTERNAL_SERVER_ERROR.equals(response.getStatusCode())) {
                            final var data = getData(response.getBody());
                            final var reason = data.getString(R_REASON, "");
                            if (reason.contains("start")) {
                                log.info("Failed to claim farming for profile: {}. Because farming session is not started", id);
                                profile.setNextClaimedAt(0L);
                                saveProfile(id, profile);
                                promise.complete(profile);
                                return;
                            }
                        }

                        promise.fail(throwable);
                    });
        });
    }

    @Override
    public Future<Profile> startFarming(String id) {
        log.info("Start farming for profile: {}", id);

        final var profile = getProfile(id);

        if (profile.canNotClaim()) {
            log.info("Failed to start farming for profile: {}. Because time is not enough", id);
            log.debug("Current time: {}, Next claimed at: {}", System.currentTimeMillis(), profile.getNextClaimedAt());
            return Future.succeededFuture(profile);
        }

        if (!profile.getNextClaimedAt().equals(0L)) {
            log.info("Failed to start farming for profile: {}. Because farming session is already started", id);
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            var req = getEmptyAuthBody(profile);
            var headers = getHeaders(req);
            WebUtil.post(vertx, HOST + "/startFarm", profile, headers, req)
                    .onSuccess(buffer -> {
                        log.debug("Start farming successfully: {}", buffer);
                        final var body = getBody(buffer);
                        final var data = getData(body);
                        profile.setNextClaimedAt(getNextClaimedAt(data, profile.getNextClaimedAt()));
                        saveProfile(id, profile);
                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Error while starting farming", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    @Override
    public Future<Profile> claimTaps(String id) {
        log.info("Claim taps for profile: {}", id);

        final var profile = getProfile(id);

        if (profile.canNotClaimTaps()) {
            log.info("Failed to claim taps for profile: {}. Because time is not enough", id);
            log.debug("Current time: {}, Next claimed at: {}", System.currentTimeMillis(), profile.getNextClaimedAt());
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            var req = getAuthBody(profile);
            var dataReq = new JsonObject();
            dataReq.put(R_TAPS, profile.getAvailableTaps());
            req.put(R_DATA, dataReq);

            var headers = getHeaders(req);

            WebUtil.post(vertx, HOST + "/claimTaps", profile, headers, req)
                    .onSuccess(buffer -> {
                        log.debug("Claim taps successfully: {}", buffer);
                        final var body = getBody(buffer);
                        final var data = getData(body);
                        profile.setAvailableTaps(getAvailableTaps(data));
                        saveProfile(id, profile);
                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Error while claiming taps", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    @Override
    public void claimTasks(String id) {
        log.info("Claim all tasks for profile: {}", id);
        getTasks(id)
                .onSuccess(tasks -> {
                    log.debug("Get tasks successfully: {}", tasks);
                    tasks.forEach(task -> {
                        if (task.getPriority() < IGNORED_PRIORITY) {
                            log.debug("Claim task: {}", task);
                            return;
                        }

                        if (S_CLAIMED.equalsIgnoreCase(task.getState())) {
                            log.debug("Task is already claimed: {}", task);
                            return;
                        }




                    });
                })
                .onFailure(throwable -> log.error("Error while claiming tasks", throwable));
    }

    @Override
    public Future<List<Task>> getTasks(String id) {
        log.info("Get tasks for profile: {}", id);
        final var profile = getProfile(id);
        return Future.future(promise -> {
            var req = getEmptyAuthBody(profile);
            var headers = getHeaders(req);
            WebUtil.post(vertx, HOST + "/getUserInfo", profile, headers, req)
                    .onSuccess(buffer -> {
                        log.debug("Get tasks successfully: {}", buffer);
                        final var data = getData(buffer);
                        final var tasks = data.getJsonObject(R_TASKS).stream().map(t -> {
                            final var taskId = t.getKey();
                            final var task = (JsonObject) t.getValue();
                            return Task.builder()
                                    .taskId(taskId)
                                    .state(task.getString(R_STATE))
                                    .priority(task.getInteger(R_PRIORITY))
                                    .type(task.getString(R_TYPE))
                                    .build();
                        }).toList();
                        promise.complete(tasks);
                    })
                    .onFailure(throwable -> {
                        log.error("Error while getting tasks", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    @Override
    public Future<Profile> getUserInfo(String id) {
        log.info("Get user information for profile: {}", id);

        final var profile = getProfile(id);

        if (profile.canNotClaim()) {
            log.info("Failed to get user information for profile: {}. Because time is not enough", id);
            log.debug("Current time: {}, Next claimed at: {}", System.currentTimeMillis(), profile.getNextClaimedAt());
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            var req = getEmptyAuthBody(profile);
            var headers = getHeaders(req);
            WebUtil.post(vertx, HOST + "/getUserInfo", profile, headers, req)
                    .onSuccess(buffer -> {
                        log.debug("Get user information successfully: {}", buffer);
                        final var body = getBody(buffer);
                        final var data = getData(body);
                        profile.setNextClaimedAt(getNextClaimedAt(data, profile.getNextClaimedAt()));
                        saveProfile(id, profile);
                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Error while getting user information", throwable);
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
        headers.add("accept", "application/json, text/plain, */*");
        headers.add("accept-language", "en-US,en;q=0.9");
        headers.add("content-type", "application/json");
        headers.add("origin", "https://cexp.cex.io");
        headers.add("priority", "u=1, i");
        headers.add("referer", "https://cexp.cex.io/");
        headers.add("sec-ch-ua", "\"Google Chrome\";v=\"125\", \"Chromium\";v=\"125\", \"Not.A/Brand\";v=\"24\"");
        headers.add("sec-ch-ua-mobile", "?0");
        headers.add("sec-ch-ua-platform", "\"Linux\"");
        headers.add("sec-fetch-dest", "empty");
        headers.add("sec-fetch-mode", "cors");
        headers.add("sec-fetch-site", "same-origin");
        headers.add("user-agent", RandomUserAgent.getRandomUserAgent());
        return headers;
    }

    private MultiMap getHeaders(JsonObject payload) {
        var headers = getHeaders();
        headers.add("content-length", String.valueOf(payload.encode().length()));
        return headers;
    }

    private JsonObject getAuthBody(Profile profile) {
        final var payload = new JsonObject();
        payload.put(R_DEV_AUTH_DATA, profile.getDevAuthData());
        payload.put(R_AUTH_DATA, profile.getQueryId());
        payload.put(R_PLATFORM, "android");
        return payload;
    }

    private JsonObject getEmptyAuthBody(Profile profile) {
        var payload = getAuthBody(profile);
        payload.put(R_DATA, new JsonObject());
        return payload;
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private JsonObject getBody(Buffer buffer) {
        return new JsonObject(buffer);
    }

    private JsonObject getData(Buffer buffer) {
        return getData(getBody(buffer));
    }

    private JsonObject getData(JsonObject body) {
        return body.getJsonObject(R_DATA);
    }

    private Long getNextClaimedAt(JsonObject data, Long defaultNextClaimedAt) {
        if (!data.containsKey(R_FARM_STARTED_AT)) {
            return defaultNextClaimedAt;
        }
        var farmStartedAt = data.getString(R_FARM_STARTED_AT);
        var farmStartedAtMillis = TimeUtil.toMillis(farmStartedAt);
        // By default, the next claim is 4 hours after the farm started
        return farmStartedAtMillis + Duration.ofHours(4).toMillis();
    }

    private Integer getAvailableTaps(JsonObject data) {
        return data.getInteger(R_AVAILABLE_TAPS, 0);
    }

}
