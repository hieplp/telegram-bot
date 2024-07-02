package dev.hieplp.telegram.bot.service.impl;

import dev.hieplp.telegram.bot.common.constant.StatusCode;
import dev.hieplp.telegram.bot.common.model.CexpProfile;
import dev.hieplp.telegram.bot.common.util.CexUtil;
import dev.hieplp.telegram.bot.common.util.ClientUtil;
import dev.hieplp.telegram.bot.common.util.RandomUserAgent;
import dev.hieplp.telegram.bot.common.util.TelegramUtil;
import dev.hieplp.telegram.bot.service.CexpService;
import io.vertx.core.Future;
import io.vertx.core.MultiMap;
import io.vertx.core.Promise;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class CexpServiceImpl implements CexpService {

    private static final String HOST = "https://cexp.cex.io/api";

    private static final Map<String, CexpProfile> profiles = new ConcurrentHashMap<>();

    private final Vertx vertx;

    public CexpServiceImpl(Vertx vertx) {
        this.vertx = vertx;
    }

    @Override
    public void register(List<CexpProfile> cexpProfiles) {
        log.info("Registering CEXP with data: {}", cexpProfiles);
        cexpProfiles.forEach(profile -> {
            log.debug("Registering CEXP with data: {}", profile);

            final var userData = TelegramUtil.getUserData(profile.getQueryId());
            if (ObjectUtils.isEmpty(userData)) {
                log.error("User data is empty for profile: {}", profile);
                return;
            }

            var user = new JsonObject(userData);
            profile.setDevAuthData(user.getLong("id"));

            profiles.put(profile.getPhone(), profile);
        });
        log.debug("Registered CEXP profiles: {}", profiles);
    }

    @Override
    public void claim(String phone) {
        log.info("Claim CEXP for phone: {}", phone);

        var profile = profiles.get(phone);

        if (ObjectUtils.isEmpty(profile)) {
            log.error("Profile not found for phone: {}", phone);
            return;
        }

        getUserInfo(phone, profile)
                .onSuccess(cexpProfile -> {
                    log.debug("Claimed CEXP for phone: {} with profile: {}", phone, cexpProfile);

                    // Claim CEXP rewards
                    claim(phone, cexpProfile)
                            .onSuccess((claimRes) -> {
                                log.debug("Claimed CEXP for phone: {} with result: {}", phone, claimRes);
                                start(phone, claimRes)
                                        .onSuccess((startRes) -> log.debug("Started CEXP for phone: {} with result: {}", phone, startRes))
                                        .onFailure(e -> log.error("Failed to start CEXP for phone: {}", phone, e));

                                claimTaps(phone, claimRes)
                                        .onSuccess((claimTapsRes) -> log.debug("Claimed CEXP taps for phone: {} with result: {}", phone, claimTapsRes))
                                        .onFailure(e -> log.error("Failed to claim CEXP taps for phone: {}", phone, e));

                                claimAllTasks(phone, claimRes)
                                        .onSuccess((claimAllTasksRes) -> log.debug("Claimed all CEXP tasks for phone: {} with result: {}", phone, claimAllTasksRes))
                                        .onFailure(e -> log.error("Failed to claim all CEXP tasks for phone: {}", phone, e));
                            })
                            .onFailure(e -> log.error("Failed to claim CEXP for phone: {}", phone, e));
                })
                .onFailure(e -> log.error("Failed to claim CEXP for phone: {}", phone, e));
    }

    @Override
    public Future<CexpProfile> getUserInfo(String phone, CexpProfile profile) {
        log.info("Get CEXP user info for phone: {}", phone);
        log.debug("Get CEXP user info for phone: {} with profile: {}", phone, profile);


        if (!profile.isFarmEnded()) {
            log.debug("CEX.IO farming not ended for phone: {}", phone);
            return Future.succeededFuture(profile);
        }

        var promise = Promise.<CexpProfile>promise();

        var payload = getEmptyAuthBody(profile);
        ClientUtil.getWebClient(vertx, profile)
                .postAbs(HOST + "/getUserInfo")
                .putHeaders(getHeaders(payload))
                .sendJsonObject(payload)
                .onSuccess((res) -> {
                    if (!StatusCode.SUCCESS.equals(res.statusCode())) {
                        log.error("Failed to get CEXP user info for phone: {} with status code: {}", phone, res.statusCode());
                        promise.fail("Failed to get CEXP user info for phone: " + phone);
                        return;
                    }

                    var body = res.bodyAsJsonObject();
                    log.debug("Get CEXP user info for phone: {} with body: {}", phone, body);

                    var data = body.getJsonObject("data");
                    profiles.put(phone, appendProfileData(profile, data));

                    promise.complete(profile);
                })
                .onFailure((e) -> {
                    log.error("Failed to get CEXP user info for phone: {}", phone, e);
                    promise.fail(e);
                });

        return promise.future();
    }

    @Override
    public Future<CexpProfile> claimTaps(String phone, CexpProfile profile) {
        log.info("Claim CEXP taps for phone: {}", phone);

        if (profile.getAvailableTaps() < 1) {
            log.debug("No available taps for phone: {}", phone);
            return Future.succeededFuture(profile);
        }

        var promise = Promise.<CexpProfile>promise();

        var payload = getAuthBody(profile);
        payload.put("data", new JsonObject().put("taps", profile.getAvailableTaps()));

        ClientUtil.getWebClient(vertx, profile)
                .postAbs(HOST + "/claimTaps")
                .putHeaders(getHeaders(payload))
                .sendJsonObject(payload)
                .onSuccess((res) -> {
                    if (!StatusCode.SUCCESS.equals(res.statusCode())) {
                        log.error("Failed to claim CEXP taps for phone: {} with status code: {}", phone, res.statusCode());
                        promise.fail("Failed to claim CEXP taps for phone: " + phone);
                        return;
                    }

                    var body = res.bodyAsJsonObject();
                    log.debug("Claim CEXP taps for phone: {} with body: {}", phone, body);

                    var data = body.getJsonObject("data");
                    profiles.put(phone, appendProfileData(profile, data));

                    promise.complete(profile);
                })
                .onFailure((e) -> {
                    log.error("Failed to claim CEXP taps for phone: {}", phone, e);
                    promise.fail(e);
                });

        return promise.future();
    }

    @Override
    public Future<CexpProfile> claim(String phone, CexpProfile profile) {
        log.info("Claim farming CEXP for phone: {}", phone);
        log.debug("Claim CEXP for phone: {} with profile: {}", phone, profile);

        if (profile.getFarmEndedAt() == 0) {
            log.debug("CEX.IO farming not started for phone: {}", phone);
            return Future.succeededFuture(profile);
        }

        if (!profile.isFarmEnded()) {
            log.debug("Farm ended for phone: {}", phone);
            return Future.succeededFuture(profile);
        }

        var promise = Promise.<CexpProfile>promise();

        var payload = getEmptyAuthBody(profile);

        ClientUtil.getWebClient(vertx, profile)
                .postAbs(HOST + "/claimFarm")
                .putHeaders(getHeaders(payload))
                .sendJsonObject(payload)
                .onSuccess((res) -> {
                    if (!StatusCode.SUCCESS.equals(res.statusCode())) {
                        log.error("Failed to claim CEXP for phone: {} with status code: {}", phone, res.statusCode());
                        promise.fail("Failed to claim CEXP for phone: " + phone);
                        return;
                    }

                    var body = res.bodyAsJsonObject();
                    log.debug("Claim CEXP for phone: {} with body: {}", phone, body);

                    profiles.put(phone, profile);

                    promise.complete(profile);
                })
                .onFailure((e) -> {
                    log.error("Failed to claim CEXP for phone: {}", phone, e);
                    promise.fail(e);
                });

        return promise.future();
    }

    @Override
    public Future<CexpProfile> start(String phone, CexpProfile profile) {
        log.info("Start farming CEXP for phone: {}", phone);
        log.debug("Start CEXP for phone: {} with profile: {}", phone, profile);

        if (!profile.isFarmEnded()) {
            log.debug("Can't start farming CEXP for phone: {} because it's not ended yet", phone);
            return Future.succeededFuture(profile);
        }

        var promise = Promise.<CexpProfile>promise();

        var payload = getEmptyAuthBody(profile);

        ClientUtil.getWebClient(vertx, profile)
                .postAbs(HOST + "/startFarm")
                .putHeaders(getHeaders(payload))
                .sendJsonObject(payload)
                .onSuccess((res) -> {
                    if (!StatusCode.SUCCESS.equals(res.statusCode())) {
                        log.error("Failed to start CEXP for phone: {} with status code: {}", phone, res.statusCode());
                        promise.fail("Failed to start CEXP for phone: " + phone);
                        return;
                    }

                    var body = res.bodyAsJsonObject();
                    log.debug("Start CEXP for phone: {} with body: {}", phone, body);

                    var data = body.getJsonObject("data");
                    profiles.put(phone, appendProfileData(profile, data));

                    promise.complete(profile);
                })
                .onFailure((e) -> {
                    log.error("Failed to start CEXP for phone: {}", phone, e);
                    promise.fail(e);
                });

        return promise.future();
    }

    @Override
    public Future<CexpProfile> claimAllTasks(String phone, CexpProfile profile) {
        log.info("Claim all CEXP tasks for phone: {}", phone);
        log.debug("Claim all CEXP tasks for phone: {} with profile: {}", phone, profile);

        if (!profile.getClaimTasks()) {
            log.debug("Can't claim all CEXP tasks for phone: {} because it's not enabled", phone);
            return Future.succeededFuture(profile);
        }

        if (System.currentTimeMillis() < profile.getNextClaimTaskAt()) {
            log.debug("Can't claim all CEXP tasks for phone: {} because it's not time yet", phone);
            return Future.succeededFuture(profile);
        }

        profile.getTasks().forEach((task) -> {
            final var taskId = task.getKey();

            final var data = (JsonObject) task.getValue();
            final var state = data.getString("state");

            final var priority = data.getInteger("priority");

            if (priority < 13) {
                log.debug("Ignore CEXP task: {} for phone: {}. Priority: {}", taskId, phone, priority);
                return;
            }

            if ("Claimed".equalsIgnoreCase(state)) {
                log.debug("CEXP task: {} already claimed for phone: {}. {}", taskId, phone, state);
                return;
            }

            Future.await(checkTask(taskId, profile)
                    .onSuccess((checkId) -> {
                        if ("ReadyToCheck".equalsIgnoreCase(state)) {
                            claimTask(checkId, profile)
                                    .onComplete((claimId) -> log.debug("CEXP task: {} claimed for phone: {}", claimId, phone))
                                    .onFailure(e -> log.error("Failed to claim CEXP task: {} for phone: {}", checkId, phone, e));
                        } else if ("None".equalsIgnoreCase(state)) {
                            startTask(checkId, profile)
                                    .onSuccess((startId) -> {
                                        log.debug("CEXP task: {} started for phone: {}", startId, phone);
                                        claimTask(taskId, profile)
                                                .onSuccess((claimId) -> log.debug("CEXP task: {} claimed for phone: {}", claimId, phone))
                                                .onFailure(e -> log.error("Failed to claim CEXP task: {} for phone: {}", checkId, phone, e));
                                    })
                                    .onFailure(e -> log.error("Failed to start CEXP task: {} for phone: {}", checkId, phone, e));
                        }
                    })
                    .onFailure(e -> log.error("Failed to check CEXP task: {} for phone: {}", taskId, phone, e))
            );
            try {
                wait(Duration.ofSeconds(30).toMillis());
            } catch (Exception ignored) {
            }
        });

        // Update next claim task time.
        profile.setNextClaimTaskAt(System.currentTimeMillis() + Duration.ofDays(7).toMillis());
        profiles.put(phone, profile);

        return Future.succeededFuture(profile);
    }

    @Override
    public Future<String> claimTask(String taskId, CexpProfile profile) {
        log.info("Claim CEXP task: {} for phone: {}", taskId, profile.getPhone());
        log.debug("Claim CEXP task: {} for phone: {} with profile: {}", taskId, profile.getPhone(), profile);

        var promise = Promise.<String>promise();

        var payload = getAuthBody(profile);
        payload.put("data", new JsonObject().put("taskId", taskId));

        ClientUtil.getWebClient(vertx, profile)
                .postAbs(HOST + "/claimTask")
                .putHeaders(getHeaders(payload))
                .sendJsonObject(payload)
                .onSuccess((res) -> {
                    if (!StatusCode.SUCCESS.equals(res.statusCode())) {
                        log.error("Failed to claim CEXP task: {} for phone: {} with status code: {}", taskId, profile.getPhone(), res.statusCode());
                        promise.fail("Failed to claim CEXP task: " + taskId + " for phone: " + profile.getPhone());
                        return;
                    }

                    var body = res.bodyAsJsonObject();
                    log.debug("Claim CEXP task: {} for phone: {} with body: {}", taskId, profile.getPhone(), body);

                    promise.complete(taskId);
                })
                .onFailure((e) -> {
                    log.error("Failed to claim CEXP task: {} for phone: {}", taskId, profile.getPhone(), e);
                    promise.fail(e);
                });

        return promise.future();
    }

    @Override
    public Future<String> checkTask(String taskId, CexpProfile profile) {
        log.info("Check CEXP task: {} for phone: {}", taskId, profile.getPhone());
        log.debug("Check CEXP task: {} for phone: {} with profile: {}", taskId, profile.getPhone(), profile);

        var promise = Promise.<String>promise();

        var payload = getAuthBody(profile);
        payload.put("data", new JsonObject().put("taskId", taskId));

        ClientUtil.getWebClient(vertx, profile)
                .postAbs(HOST + "/checkTask")
                .putHeaders(getHeaders(payload))
                .sendJsonObject(payload)
                .onSuccess((res) -> {
                    if (!StatusCode.SUCCESS.equals(res.statusCode())) {
                        log.error("Failed to check CEXP task: {} for phone: {} with status code: {}", taskId, profile.getPhone(), res.statusCode());
                        promise.fail("Failed to check CEXP task: " + taskId + " for phone: " + profile.getPhone());
                        return;
                    }

                    var body = res.bodyAsJsonObject();
                    log.debug("Check CEXP task: {} for phone: {} with body: {}", taskId, profile.getPhone(), body);

                    if (body.containsKey("status")) {
                        var status = body.getString("status");
                        if ("ok".equals(status)) {
                            promise.complete(taskId);
                            return;
                        }
                    }

                    var data = body.getJsonObject("data");
                    if (data.containsKey("reason")) {
                        var reason = data.getString("reason");
                        if ("Task is not at ReadyToCheck state".equals(reason)) {
                            promise.complete(taskId);
                            return;
                        }
                    }

                    promise.fail("Task is not ready to check for phone: " + profile.getPhone());
                })
                .onFailure((e) -> {
                    log.error("Failed to check CEXP task: {} for phone: {}", taskId, profile.getPhone(), e);
                    promise.fail(e);
                });

        return promise.future();
    }

    @Override
    public Future<String> startTask(String taskId, CexpProfile profile) {
        log.info("Start CEXP task: {} for phone: {}", taskId, profile.getPhone());
        log.debug("Start CEXP task: {} for phone: {} with profile: {}", taskId, profile.getPhone(), profile);

        var promise = Promise.<String>promise();

        var payload = getAuthBody(profile);
        payload.put("data", new JsonObject().put("taskId", taskId));

        ClientUtil.getWebClient(vertx, profile)
                .postAbs(HOST + "/startTask")
                .putHeaders(getHeaders(payload))
                .sendJsonObject(payload)
                .onSuccess((res) -> {
                    if (!StatusCode.SUCCESS.equals(res.statusCode())) {
                        log.error("Failed to start CEXP task: {} for phone: {} with status code: {}", taskId, profile.getPhone(), res.statusCode());
                        promise.fail("Failed to start CEXP task: " + taskId + " for phone: " + profile.getPhone());
                        return;
                    }

                    var body = res.bodyAsJsonObject();
                    log.debug("Start CEXP task: {} for phone: {} with body: {}", taskId, profile.getPhone(), body);

                    promise.complete(taskId);
                })
                .onFailure((e) -> {
                    log.error("Failed to start CEXP task: {} for phone: {}", taskId, profile.getPhone(), e);
                    promise.fail(e);
                });

        return promise.future();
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
        headers.add("content-length", String.valueOf(payload.toBuffer().length()));
        return headers;
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private JsonObject getAuthBody(CexpProfile profile) {
        var payload = new JsonObject();
        payload.put("devAuthData", profile.getDevAuthData());
        payload.put("authData", profile.getQueryId());
        payload.put("platform", "android");
        return payload;
    }

    private JsonObject getEmptyAuthBody(CexpProfile profile) {
        var payload = getAuthBody(profile);
        payload.put("data", new JsonObject());
        return payload;
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private CexpProfile appendProfileData(CexpProfile profile, JsonObject data) {
        profile.setFarmEndedAt(CexUtil.getFarmEndedAt(data, profile.getFarmEndedAt()));
        profile.setAvailableTaps(CexUtil.getAvailableTaps(data));
        if (data.containsKey("tasks")) {
            profile.setTasks(data.getJsonObject("tasks"));
        }
        return profile;
    }
}
