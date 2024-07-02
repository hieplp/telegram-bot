package dev.hieplp.telegram.bot.service.impl;

import dev.hieplp.telegram.bot.common.constant.StatusCode;
import dev.hieplp.telegram.bot.common.exception.UnknownException;
import dev.hieplp.telegram.bot.common.model.TimeFarmProfile;
import dev.hieplp.telegram.bot.common.util.ClientUtil;
import dev.hieplp.telegram.bot.common.util.RandomUserAgent;
import dev.hieplp.telegram.bot.service.TimeFarmService;
import io.vertx.core.Future;
import io.vertx.core.MultiMap;
import io.vertx.core.Promise;
import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class TimeFarmServiceImpl implements TimeFarmService {

    private static final String HOST = "https://tg-bot-tap.laborx.io/api/v1";

    private static final Map<String, TimeFarmProfile> profiles = new ConcurrentHashMap<>();

    private final Vertx vertx;
    private TimeFarmProfile profile;

    public TimeFarmServiceImpl(Vertx vertx) {
        this.vertx = vertx;
    }

    @Override
    public void register(List<TimeFarmProfile> timeFarmProfiles) {
        log.info("Registering TimeFarm profiles: {}", timeFarmProfiles);
        timeFarmProfiles.forEach(profile -> profiles.put(profile.getPhone(), profile));
    }

    @Override
    public void claim(String phone) {
        log.info("Claiming TimeFarm for phone: {}", phone);

        var profile = profiles.get(phone);

        if (ObjectUtils.isEmpty(profile)) {
            log.error("Profile not found for phone: {}", phone);
            return;
        }

        getToken(phone, profile)
                .onSuccess((tokenRes) -> {
                    log.debug("Profile after getting token: {}", tokenRes);

                    completeAllTasks(phone, tokenRes)
                            .onSuccess((taskRes) -> log.debug("Profile after completing all tasks: {}", taskRes))
                            .onFailure((err) -> log.error("Failed to complete all tasks for phone: {}", phone, err));

                    getFarming(phone, tokenRes)
                            .onSuccess((farmingRes) -> {
                                log.debug("Profile after getting farming: {}", farmingRes);
                                claim(phone, farmingRes)
                                        .onSuccess((claimRes) -> log.debug("Profile after claiming: {}", claimRes))
                                        .onFailure((err) -> log.error("Failed to claim TimeFarm for phone: {}", phone, err));
                            })
                            .onFailure((err) -> {
                                log.error("Failed to claim TimeFarm for phone: {}", phone, err);
                            });
                })
                .onFailure((err) -> {
                    log.error("Failed to claim TimeFarm for phone: {}", phone, err);
                });
    }

    @Override
    public Future<TimeFarmProfile> getToken(String phone, TimeFarmProfile profile) {
        log.info("Getting token for phone: {}", phone);

        var promise = Promise.<TimeFarmProfile>promise();

        if (System.currentTimeMillis() < profile.getAccessExpiredAt()) {
            log.info("Token is still valid for phone: {}", phone);
            promise.complete(profile);
            return promise.future();
        }

        var headers = getHeaders();
        headers.set("Content-Length", String.valueOf(profile.getQueryId().length()));

        ClientUtil.getWebClient(vertx, profile)
                .postAbs(HOST + "/auth/validate-init")
                .putHeaders(headers)
                .sendBuffer(Buffer.buffer(profile.getQueryId()))
                .onSuccess((res) -> {
                    if (!StatusCode.SUCCESS.equals(res.statusCode())) {
                        throw new UnknownException("Failed to get TimeFarm token for phone: " + phone);
                    }

                    var body = res.bodyAsJsonObject();
                    log.info("TimeFarm token response: {}", body);

                    //
                    final var token = body.getString("token");
                    profile.setAccessToken(token);

                    // As default, TimeFarm token has lifetime of 24 hours.
                    // But we will set it to 12 hours to avoid any unexpected issues.
                    var expiredAt = System.currentTimeMillis() + Duration.ofHours(12).toMillis();
                    profile.setAccessExpiredAt(expiredAt);

                    profiles.put(phone, profile);
                    promise.complete(profile);
                })
                .onFailure((err) -> {
                    log.error("Failed to get TimeFarm token for phone: {}", phone, err);
                    promise.fail(err);
                });

        return promise.future();
    }

    @Override
    public Future<TimeFarmProfile> getFarming(String phone, TimeFarmProfile profile) {
        log.info("Get TimeFarm farming for phone: {}", phone);

        var promise = Promise.<TimeFarmProfile>promise();

        if (System.currentTimeMillis() < profile.getClaimedAt()) {
            log.debug("Farming is not over for phone: {}", phone);
            promise.complete(profile);
            return promise.future();
        }

        var headers = getHeaders();
        headers.add("Authorization", "Bearer " + profile.getAccessToken());

        ClientUtil.getWebClient(vertx, profile)
                .getAbs(HOST + "/farming/info")
                .putHeaders(headers)
                .send()
                .onSuccess((res) -> {
                    if (!StatusCode.SUCCESS.equals(res.statusCode())) {
                        log.error("Failed to get TimeFarm farming for phone: {} {}", phone, res.bodyAsString());
                        throw new UnknownException("Failed to get TimeFarm farming for phone: " + phone);
                    }

                    var body = res.bodyAsJsonObject();
                    log.info("TimeFarm farming response: {}", body);

                    // Calculate the time when farming is over.
                    appendFarmedAt(profile, body);

                    // Update profile
                    profiles.put(phone, appendFarmedAt(profile, body));

                    promise.complete(profile);
                })
                .onFailure((err) -> {
                    log.error("Failed to get TimeFarm farming for phone: {}", phone, err);
                    promise.fail(err);
                });

        return promise.future();
    }

    @Override
    public Future<TimeFarmProfile> claim(String phone, TimeFarmProfile profile) {
        log.info("Claiming TimeFarm for phone: {} with profile: {}", phone, profile);

        var promise = Promise.<TimeFarmProfile>promise();

        // Check if claimed time is reached
        var currentTimestamp = System.currentTimeMillis();
        if (profile.getClaimedAt() > currentTimestamp) {
            log.info("Claimed time ({}) is not reached for phone: {}", profile.getClaimedAt(), phone);
            promise.complete(profile);
            return promise.future();
        }

        // Start farming
        if (profile.getClaimedAt().equals(0L)) {
            start(phone, profile)
                    .onSuccess(promise::complete)
                    .onFailure(promise::fail);
        }
        // Claim farming
        else {
            var payload = "{}";
            ClientUtil.getWebClient(vertx, profile)
                    .postAbs(HOST + "/farming/finish")
                    .putHeaders(getHeaders(profile, payload))
                    .sendBuffer(Buffer.buffer(payload))
                    .onSuccess((res) -> {
                        if (!StatusCode.SUCCESS.equals(res.statusCode()) && !StatusCode.FORBIDDEN.equals(res.statusCode())) {
                            throw new UnknownException("Failed to claim TimeFarm for phone: " + phone);
                        }

                        if (StatusCode.FORBIDDEN.equals(res.statusCode())) {
                            log.info("Cannot finish farming for phone: {}. It's already finished.", phone);
                            promise.complete(profile);
                            return;
                        }

                        // Reset claimed time
                        profile.setClaimedAt(0L);

                        // Update profile
                        profiles.put(phone, profile);

                        start(phone, profile)
                                .onSuccess(promise::complete)
                                .onFailure(promise::fail);
                    })
                    .onFailure((err) -> {
                        log.error("Failed to claim TimeFarm for phone: {}", phone, err);
                        promise.fail(err);
                    });
        }

        return promise.future();
    }

    @Override
    public Future<TimeFarmProfile> start(String phone, TimeFarmProfile profile) {
        log.info("Starting TimeFarm for phone: {} with profile: {}", phone, profile);

        if (profile.getClaimedAt() > System.currentTimeMillis()) {
            log.info("Claimed time is not reached for phone: {}", phone);
            return Future.succeededFuture(profile);
        }

        var promise = Promise.<TimeFarmProfile>promise();
        var payload = "{}";
        ClientUtil.getWebClient(vertx, profile)
                .postAbs(HOST + "/farming/start")
                .putHeaders(getHeaders(profile, payload))
                .sendBuffer(Buffer.buffer(payload))
                .onSuccess((res) -> {
                    if (StatusCode.FORBIDDEN.equals(res.statusCode())) {
                        log.info("TimeFarm is already started for phone: {}", phone);
                        promise.complete(profile);
                        return;
                    }

                    if (!StatusCode.SUCCESS.equals(res.statusCode())) {
                        log.error("Failed to start TimeFarm for phone: {}", phone);
                        promise.fail(new UnknownException("Failed to start TimeFarm for phone: " + phone));
                        return;
                    }

                    var body = res.bodyAsJsonObject();
                    log.info("TimeFarm start response: {}", body);

                    // Calculate the time when farming is over.
                    var newProfile = appendFarmedAt(profile, body);

                    // Update profile
                    profiles.put(phone, newProfile);

                    promise.complete(newProfile);
                })
                .onFailure((err) -> {
                    log.error("Failed to start TimeFarm for phone: {}", phone, err);
                    promise.fail(err);
                });

        return promise.future();
    }

    @Override
    public Future<TimeFarmProfile> completeAllTasks(String phone, TimeFarmProfile profile) {
        log.info("Completing TimeFarm task for phone: {} with profile: {}", phone, profile);

        if (!profile.getClaimTasks()) {
            log.info("Claim tasks is disabled for phone: {}", phone);
            return Future.succeededFuture(profile);
        }

        if (profile.getAllTaskCompleted()) {
            log.info("All tasks are already completed for phone: {}", phone);
            return Future.succeededFuture(profile);
        }

        var promise = Promise.<TimeFarmProfile>promise();
        ClientUtil.getWebClient(vertx, profile)
                .getAbs(HOST + "/tasks")
                .putHeaders(getHeaders(profile))
                .send()
                .onSuccess((res) -> {
                    if (!StatusCode.SUCCESS.equals(res.statusCode())) {
                        promise.fail(new UnknownException("Failed to complete TimeFarm task for phone: " + phone));
                        return;
                    }

                    var body = res.bodyAsJsonArray();
                    body.forEach(obj -> {
                        var task = (JsonObject) obj;

                        var taskId = task.getString("id");

                        final var type = task.getString("type");

                        if ("TELEGRAM".equals(type)) {
                            log.debug("Skipping TELEGRAM task: {} for phone: {}", taskId, phone);
                            return;
                        }

                        if (task.containsKey("submission")) {
                            var submission = task.getJsonObject("submission");
                            var status = submission.getString("status");
                            if ("CLAIMED".equals(status)) {
                                log.debug("Task: {} is already claimed for phone: {}", taskId, phone);
                            } else if ("COMPLETED".equals(status)) {
                                log.debug("Task: {} is already completed for phone: {}", taskId, phone);
                                claimTask(taskId, profile);
                            }
                        } else {
                            completeTask(taskId, profile)
                                    .onSuccess((id) -> {
                                        log.debug("Task: {} is completed for phone: {}", id, phone);
                                        claimTask(id, profile);
                                    })
                                    .onFailure((err) -> log.error("Failed to complete task: {}", taskId, err));
                        }
                    });

                    profile.setAllTaskCompleted(true);
                    profiles.put(phone, profile);

                    promise.complete(profile);
                })
                .onFailure((err) -> {
                    log.error("Failed to complete TimeFarm task for phone: {}", phone, err);
                    promise.fail(err);
                });
        return promise.future();
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private MultiMap getHeaders() {
        final var headers = MultiMap.caseInsensitiveMultiMap();
        headers.add("Host", "tg-bot-tap.laborx.io");
        headers.add("Connection", "keep-alive");
        headers.add("Content-Type", "text/plain;charset=UTF-8");
        headers.add("Accept", "*/*");
//        headers.add("Accept-Encoding", "gzip, deflate, br");
        headers.add("Accept-Language", "en,en-US;q=0.9");
        headers.add("Origin", "https://tg-tap-miniapp.laborx.io");
        headers.add("X-Requested-With", "org.telegram.messenger");
        headers.add("Sec-Fetch-Site", "same-site");
        headers.add("Sec-Fetch-Mode", "cors");
        headers.add("Sec-Fetch-Dest", "empty");
        headers.add("Sec-ch-ua", "\"Google Chrome\";v=\"89\", \"Chromium\";v=\"89\", \";Not A Brand\";v=\"99\"");
        headers.add("Sec-ch-ua-mobile", "?0");
        headers.add("Sec-ch-ua-platform", "\"Windows\"");
        headers.add("Referer", "https://tg-tap-miniapp.laborx.io/");
        headers.add("priority", "u=1, i");
        headers.add("User-Agent", RandomUserAgent.getRandomUserAgent());
        return headers;
    }

    private MultiMap getHeaders(TimeFarmProfile profile) {
        var headers = getHeaders();
        headers.add("Authorization", "Bearer " + profile.getAccessToken());
        return headers;
    }

    private MultiMap getHeaders(TimeFarmProfile profile, JsonObject body) {
        var headers = getHeaders(profile);
        headers.set("Content-Length", String.valueOf(body.toString().length()));
        return headers;
    }

    public MultiMap getHeaders(TimeFarmProfile profile, String payload) {
        var headers = getHeaders(profile);
        headers.set("Content-Length", String.valueOf(payload.length()));
        return headers;
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private TimeFarmProfile appendFarmedAt(TimeFarmProfile profile, JsonObject body) {
        var farmingDurationInSec = body.getLong("farmingDurationInSec");
        var activeFarmingStartedAt = body.getString("activeFarmingStartedAt");
        if (ObjectUtils.isEmpty(farmingDurationInSec) || ObjectUtils.isEmpty(activeFarmingStartedAt)) {
            return profile;
        }
        var milliseconds = Instant.parse(activeFarmingStartedAt).toEpochMilli();
        // var milliseconds = Instant.parse(activeFarmingStartedAt).toEpochMilli() - Duration.ofHours(7).toMillis();
        var farmedAt = milliseconds + Duration.ofSeconds(farmingDurationInSec).toMillis();
        profile.setClaimedAt(farmedAt);
        return profile;
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private Future<String> completeTask(String taskId, TimeFarmProfile profile) {
        var promise = Promise.<String>promise();
        var payload = "{}";
        ClientUtil.getWebClient(vertx, profile)
                .postAbs(HOST + "/tasks/" + taskId + "/submissions")
                .putHeaders(getHeaders(profile, payload))
                .sendBuffer(Buffer.buffer(payload))
                .onSuccess((res) -> {
                    if (!StatusCode.SUCCESS.equals(res.statusCode())) {
                        promise.fail(new UnknownException("Failed to complete task: " + taskId));
                        return;
                    }
                    log.debug("Completed task: {}", taskId);
                    promise.complete(taskId);
                })
                .onFailure((err) -> {
                    log.error("Failed to complete task: {}", taskId, err);
                    promise.fail(err);
                });
        return promise.future();
    }

    private void claimTask(String taskId, TimeFarmProfile profile) {
        var payload = "{}";
        ClientUtil.getWebClient(vertx, profile)
                .postAbs(HOST + "/tasks/" + taskId + "/claims")
                .putHeaders(getHeaders(profile, payload))
                .sendBuffer(Buffer.buffer(payload))
                .onSuccess((res) -> {
                    if (!StatusCode.SUCCESS.equals(res.statusCode())) {
                        log.debug("Failed to claim task: {} with response: {}", taskId, res.body());
                        throw new UnknownException("Failed to claim task: " + taskId);
                    }
                    log.debug("Claimed task: {}", taskId);
                })
                .onFailure((err) -> {
                    log.error("Failed to claim task: {}", taskId, err);
                });
    }
}
