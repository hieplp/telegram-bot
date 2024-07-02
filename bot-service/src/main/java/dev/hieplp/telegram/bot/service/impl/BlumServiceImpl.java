package dev.hieplp.telegram.bot.service.impl;

import dev.hieplp.telegram.bot.common.constant.StatusCode;
import dev.hieplp.telegram.bot.common.model.BlumProfile;
import dev.hieplp.telegram.bot.common.util.ClientUtil;
import dev.hieplp.telegram.bot.common.util.RandomUtil;
import dev.hieplp.telegram.bot.service.BlumService;
import io.vertx.core.Future;
import io.vertx.core.MultiMap;
import io.vertx.core.Promise;
import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class BlumServiceImpl implements BlumService {

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private static final String GATEWAY_HOST = "https://gateway.blum.codes/v1";

    private static final String GAME_HOST = "https://game-domain.blum.codes/api/v1";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private static final Long NEXT_GAME_DELAY = Duration.ofSeconds(10).toMillis();
    private static final Long GAME_DELAY = Duration.ofSeconds(30).toMillis();
    private static final Integer MAX_GAMES = 5;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private static final Integer MIN_POINTS = 250;
    private static final Integer MAX_POINTS = 300;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private static final Map<String, BlumProfile> profiles = new ConcurrentHashMap<>();

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private final Vertx vertx;

    public BlumServiceImpl(Vertx vertx) {
        this.vertx = vertx;
    }

    @Override
    public void register(List<BlumProfile> blumProfiles) {
        log.info("Registering Blum profiles: {}", blumProfiles);
        blumProfiles.forEach(profile -> profiles.put(profile.getPhone(), profile));
    }

    @Override
    public void claim(String phone) {
        log.info("Claiming for phone: {}", phone);

        var profile = profiles.get(phone);
        log.debug("Claiming for phone: {} with profile: {}", phone, profile);

        if (ObjectUtils.isEmpty(profile)) {
            log.error("Profile not found for phone: {}", phone);
            return;
        }

        getAccessToken(phone, profile)
                .onSuccess(res -> {
                    log.debug("Claiming for phone: {} with profile: {}", phone, res);

                    // Checkin
                    checkin(phone, res)
                            .onSuccess((result) -> log.debug("Blum checkin success for phone: {}", phone))
                            .onFailure((err) -> log.error("Failed to Blum checkin for phone: {}", phone, err));

                    // Complete all tasks
                    completeAllTasks(phone, res)
                            .onSuccess((result) -> log.debug("Complete all Blum tasks success for phone: {} with response: {}", phone, res))
                            .onFailure((err) -> log.error("Failed to complete all Blum tasks for phone: {}", phone, err));

                    // Get balance
                    getBalance(phone, res)
                            .onSuccess((balanceRes) -> {
                                log.debug("Get balance success for phone: {}", phone);
                                claim(phone, balanceRes)
                                        .onSuccess((claimResult) -> {
                                            log.debug("Claim success for phone: {}", phone);
                                            startFarm(phone, claimResult)
                                                    .onSuccess((farmResult) -> log.debug("Start farm success for phone: {}", phone))
                                                    .onFailure((err) -> log.error("Failed to start farm for phone: {}", phone, err));
                                        })
                                        .onFailure((err) -> log.error("Failed to claim for phone: {}", phone, err));
                            })
                            .onFailure((err) -> log.error("Failed to get balance for phone: {}", phone, err));
                })
                .onFailure(err -> log.error("Failed to claim for phone: {} with error: {}", phone, err));
    }

    @Override
    public Future<BlumProfile> getAccessToken(String phone, BlumProfile profile) {
        log.info("Get access token for phone: {}", phone);
        log.debug("Get access token for phone: {} with profile: {}", phone, profile);

        // If profile already has access token and it's not expired
        if (!profile.isAccessExpired()) {
            log.info("Profile already has access token: {}", profile);
            return Future.succeededFuture(profile);
        }

        // If profile has access token, but it's expired
        // And profile has not expired refresh token
        if (profile.isRefreshExpired()) {
            return getRefreshToken(phone, profile);
        }

        // If profile has refresh token, but it's expired
        // Get new refresh token
        return renewAccessToken(phone, profile);
    }

    @Override
    public Future<BlumProfile> getRefreshToken(String phone, BlumProfile profile) {
        log.info("Get refresh token for phone: {}", phone);
        log.debug("Get refresh token for phone: {} with profile: {}", phone, profile);

        var promise = Promise.<BlumProfile>promise();

        var payload = new JsonObject();
        payload.put("query", profile.getQueryId());

        var headers = getHeaders(payload.toString());

        ClientUtil.getWebClient(vertx, profile)
                .postAbs(GATEWAY_HOST + "/auth/provider/PROVIDER_TELEGRAM_MINI_APP")
                .putHeaders(headers)
                .sendJsonObject(payload)
                .onSuccess(res -> {
                    if (!StatusCode.SUCCESS.equals(res.statusCode())) {
                        log.error("Failed to get access token for phone: {} with response: {}", phone, res.body());
                        promise.fail("Failed to get access token");
                        return;
                    }

                    final var body = res.bodyAsJsonObject();
                    log.debug("Access token response: {}", body);

                    final var token = body.getJsonObject("token");

                    final var accessToken = token.getString("access");
                    appendAccessToken(accessToken, profile);

                    final var refreshToken = token.getString("refresh");
                    appendRefreshToken(refreshToken, profile);

                    profiles.put(phone, profile);

                    promise.complete(profile);
                })
                .onFailure(err -> {
                    log.error("Failed to get access token for phone: {} with error: {}", phone, err);
                    promise.fail(err);
                });

        return promise.future();
    }

    @Override
    public Future<BlumProfile> renewAccessToken(String phone, BlumProfile profile) {
        log.info("Renew access token for phone: {}", phone);
        log.debug("Renew access token for phone: {} with profile: {}", phone, profile);

        if (profile.isRefreshExpired()) {
            log.error("Refresh token is expired for phone: {}", phone);
            return Future.failedFuture("Refresh token is expired");
        }

        var promise = Promise.<BlumProfile>promise();

        var payload = new JsonObject();
        payload.put("refresh", profile.getRefreshToken());

        var headers = getHeaders(payload.toString());

        ClientUtil.getWebClient(vertx, profile)
                .postAbs(GATEWAY_HOST + "/auth/refresh")
                .putHeaders(headers)
                .sendJsonObject(payload)
                .onSuccess(res -> {
                    if (!StatusCode.SUCCESS.equals(res.statusCode())) {
                        log.error("Failed to renew access token for phone: {} with response: {}", phone, res.body());
                        promise.fail("Failed to renew access token");
                        return;
                    }

                    final var body = res.bodyAsJsonObject();
                    log.debug("Renew access token response: {}", body);

                    final var accessToken = body.getString("access");
                    appendAccessToken(accessToken, profile);

                    final var refreshToken = body.getString("refresh");
                    appendRefreshToken(refreshToken, profile);

                    profiles.put(phone, profile);

                    promise.complete(profile);
                })
                .onFailure(err -> {
                    log.error("Failed to renew access token for phone: {} with error: {}", phone, err);
                    promise.fail(err);
                });

        return promise.future();
    }

    @Override
    public Future<BlumProfile> checkin(String phone, BlumProfile profile) {
        log.info("Checkin for phone: {}", phone);
        log.debug("Checkin for phone: {} with profile: {}", phone, profile);

        if (System.currentTimeMillis() < profile.getNextCheckinAt()) {
            log.info("Checkin time is not reached for phone: {}", phone);
            return Future.succeededFuture(profile);
        }

        var promise = Promise.<BlumProfile>promise();

        final var claimPath = GAME_HOST + "/daily-reward?offset=-420";
        final var defaultNextCheckinAt = System.currentTimeMillis() + Duration.ofHours(12).toMillis();

        ClientUtil.getWebClient(vertx, profile)
                .getAbs(claimPath)
                .putHeaders(getHeaders(profile))
                .send()
                .onSuccess(res -> {
                    if (StatusCode.NOT_FOUND.equals(res.statusCode())) {
                        log.info("Already checked in for phone: {}", phone);

                        profile.setNextCheckinAt(defaultNextCheckinAt);
                        profiles.put(phone, profile);

                        promise.complete(profile);
                        return;
                    }

                    if (!StatusCode.SUCCESS.equals(res.statusCode())) {
                        log.error("Failed to checkin for phone: {} with response: {}", phone, res.body());
                        promise.fail("Failed to checkin");
                        return;
                    }

                    // Call checkin API
                    var payload = "{}";
                    var headers = getHeaders(profile, payload);

                    ClientUtil.getWebClient(vertx, profile)
                            .postAbs(claimPath)
                            .putHeaders(headers)
                            .sendBuffer(Buffer.buffer(payload))
                            .onSuccess((response) -> {
                                if (!StatusCode.SUCCESS.equals(response.statusCode())) {
                                    log.error("Failed to checkin for phone: {} with response: {}", phone, response.bodyAsString());
                                    promise.fail("Failed to checkin");
                                    return;
                                }

                                var body = response.bodyAsJsonObject();
                                log.info("Checkin response: {}", body);

                                profile.setNextCheckinAt(defaultNextCheckinAt);
                                profiles.put(phone, profile);

                                promise.complete(profile);
                            })
                            .onFailure(err -> {
                                log.error("Failed to checkin for phone: {} with error: {}", phone, err);
                                promise.fail(err);
                            });
                })
                .onFailure(err -> {
                    log.error("Failed to checkin for phone: {} with error: {}", phone, err);
                    promise.fail(err);
                });

        return promise.future();
    }

    @Override
    public Future<BlumProfile> getBalance(String phone, BlumProfile profile) {
        log.info("Get balance for phone: {}", phone);
        log.debug("Get balance for phone: {} with profile: {}", phone, profile);

        if (System.currentTimeMillis() < profile.getNextClaimAt()) {
            log.info("Get balance time is not reached for phone: {}", phone);
            return Future.succeededFuture(profile);
        }

        var promise = Promise.<BlumProfile>promise();
        ClientUtil.getWebClient(vertx, profile)
                .getAbs(GAME_HOST + "/user/balance")
                .putHeaders(getHeaders(profile))
                .send()
                .onSuccess((response) -> {
                    if (!StatusCode.SUCCESS.equals(response.statusCode())) {
                        log.error("Failed to get balance for phone: {} with response: {}", phone, response.bodyAsString());
                        promise.fail("Failed to get balance");
                        return;
                    }

                    var body = response.bodyAsJsonObject();
                    log.info("Balance response: {}", body);

                    if (body.containsKey("farming")) {
                        var farming = body.getJsonObject("farming");

                        if (farming.containsKey("endTime")) {
                            log.debug("Farming is started for phone: {}", phone);
                            var endTime = farming.getLong("endTime");
                            profile.setNextClaimAt(endTime);
                        } else {
                            log.debug("Farming is not started yet for phone: {}", phone);
                            profile.setNextClaimAt(0L);
                        }
                    }

                    if (body.containsKey("playPasses")) {
                        var playPasses = body.getInteger("playPasses");
                        profile.setAvailableGames(playPasses);
                    }

                    // Update profile
                    profiles.put(phone, profile);

                    promise.complete(profile);
                })
                .onFailure((err) -> {
                    log.error("Failed to get balance for phone: {} with error: {}", phone, err);
                    promise.fail(err);
                });

        return promise.future();
    }

    @Override
    public Future<BlumProfile> claim(String phone, BlumProfile profile) {
        log.info("Claim for phone: {}", phone);
        log.debug("Claim for phone: {} with profile: {}", phone, profile);

        if (profile.getNextClaimAt() == 0) {
            log.info("Farming is not started yet for phone: {}", phone);
            return Future.succeededFuture(profile);
        }

        if (System.currentTimeMillis() < profile.getNextClaimAt()) {
            log.info("Claim time is not reached for phone: {}", phone);
            return Future.succeededFuture(profile);
        }

        var promise = Promise.<BlumProfile>promise();

        var payload = "{}";
        ClientUtil.getWebClient(vertx, profile)
                .postAbs(GAME_HOST + "/farming/claim")
                .putHeaders(getHeaders(profile, payload))
                .sendBuffer(Buffer.buffer(payload))
                .onSuccess((response) -> {
                    if (StatusCode.SUCCESS.equals(response.statusCode())) {
                        log.info("Claim success for phone: {}", phone);
                        log.debug("Claim response: {}", response.bodyAsString());
                        promise.complete(profile);
                        return;
                    }

                    if (StatusCode.UNKNOWN.equals(response.statusCode())) {
                        log.info("It's too early to claim for phone: {}", phone);
                        log.debug("Claim response: {}", response.bodyAsString());
                        promise.complete(profile);
                    }

                    log.error("Failed to claim for phone: {} with response: {}", phone, response.bodyAsString());
                    promise.fail("Failed to claim");
                })
                .onFailure((err) -> {
                    log.error("Failed to claim for phone: {} with error: {}", phone, err);
                    promise.fail(err);
                });

        return promise.future();
    }

    @Override
    public Future<BlumProfile> startFarm(String phone, BlumProfile profile) {
        log.info("Start farm for phone: {}", phone);
        log.debug("Start farm for phone: {} with profile: {}", phone, profile);

        if (System.currentTimeMillis() < profile.getNextClaimAt()) {
            log.info("Start farm time is not reached for phone: {}", phone);
            return Future.succeededFuture(profile);
        }

        var promise = Promise.<BlumProfile>promise();
        var payload = "{}";
        ClientUtil.getWebClient(vertx, profile)
                .postAbs(GAME_HOST + "/farming/start")
                .putHeaders(getHeaders(profile, payload))
                .sendBuffer(Buffer.buffer(payload))
                .onSuccess((response) -> {
                    if (!StatusCode.SUCCESS.equals(response.statusCode())) {
                        log.error("Failed to start farm for phone: {} with response: {}", phone, response.bodyAsString());
                        promise.fail("Failed to start farm");
                        return;
                    }

                    var body = response.bodyAsJsonObject();
                    log.debug("Start farm response: {}", body);

                    var endTime = body.getLong("endTime");
                    profile.setNextClaimAt(endTime);

                    profiles.put(phone, profile);

                    promise.complete(profile);
                })
                .onFailure((err) -> {
                    log.error("Failed to start farm for phone: {} with error: {}", phone, err);
                    promise.fail(err);
                });

        return promise.future();
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    @Override
    public Future<BlumProfile> completeAllTasks(String phone, BlumProfile profile) {
        log.info("Complete all Blum tasks for phone: {}", phone);
        log.debug("Complete all Blum tasks for phone: {} with profile: {}", phone, profile);

        if (profile.getAllTasksCompleted()) {
            log.info("All Blum tasks are completed for phone: {}", phone);
            return Future.succeededFuture(profile);
        }

        var promise = Promise.<BlumProfile>promise();
        ClientUtil.getWebClient(vertx, profile)
                .getAbs(GAME_HOST + "/tasks")
                .putHeaders(getHeaders(profile))
                .send()
                .onSuccess((res) -> {
                    if (!StatusCode.SUCCESS.equals(res.statusCode())) {
                        log.error("Failed to get tasks for phone: {} with response: {}", phone, res.bodyAsString());
                        promise.fail("Failed to get tasks");
                        return;
                    }

                    var body = res.bodyAsJsonArray();
                    body.forEach(obj -> {
                        final var task = (JsonObject) obj;

                        final var taskId = task.getString("id");
                        final var title = task.getString("title");
                        final var type = task.getString("type");
                        final var status = task.getString("status");

                        if ("PROGRESS_TARGET".equals(type)) {
                            log.debug("Blum task: {} with id: {} is a PROGRESS_TARGET task for phone: {}", title, taskId, phone);
                            return;
                        }

                        if ("READY_FOR_CLAIM".equals(status)) {
                            claimTask(taskId, profile)
                                    .onSuccess((result) -> log.debug("Blum task: {} claimed successfully for phone: {}", title, phone))
                                    .onFailure((err) -> log.error("Failed to claim Blum task: {} for phone: {}", title, phone, err));
                        } else if ("NOT_STARTED".equals(status)) {
                            startTask(taskId, profile)
                                    .onSuccess((result) -> {
                                        log.debug("Blum task: {} started successfully for phone: {}", title, phone);
                                        claimTask(taskId, profile)
                                                .onSuccess((cl) -> log.debug("Blum task: {} claimed successfully for phone: {}", title, phone))
                                                .onFailure((clErr) -> log.error("Failed to claim Blum task: {} for phone: {}", title, phone, clErr));
                                    })
                                    .onFailure((err) -> log.error("Failed to start Blum task: {} for phone: {}", title, phone, err));
                        } else {
                            log.debug("Blum task: {} with id: {} is already completed for phone: {}", title, taskId, phone);
                        }
                    });

                    profile.setAllTasksCompleted(true);
                    profiles.put(phone, profile);

                    promise.complete(profile);
                })
                .onFailure((err) -> {
                    log.error("Failed to complete all Blum tasks for phone: {} with error: {}", phone, err);
                    promise.fail(err);
                });

        return promise.future();
    }

    @Override
    public Future<String> startTask(String taskId, BlumProfile profile) {
        log.info("Start Blum task for task id: {}", taskId);
        log.debug("Start Blum task for task id: {} with profile: {}", taskId, profile);

        var promise = Promise.<String>promise();
        var payload = "{}";
        ClientUtil.getWebClient(vertx, profile)
                .postAbs(GAME_HOST + "/tasks/" + taskId + "/start")
                .putHeaders(getHeaders(profile, payload))
                .sendBuffer(Buffer.buffer(payload))
                .onSuccess((response) -> {
                    if (!StatusCode.SUCCESS.equals(response.statusCode())) {
                        log.error("Failed to start Blum task for task id: {} with response: {}", taskId, response.bodyAsString());
                        promise.fail("Failed to start Blum task");
                        return;
                    }

                    log.info("Blum task: {} started successfully for phone: {}", taskId, profile.getPhone());
                    promise.complete(taskId);
                })
                .onFailure((err) -> {
                    log.error("Failed to start Blum task for task id: {} with error: {}", taskId, err);
                    promise.fail(err);
                });

        return promise.future();
    }

    @Override
    public Future<String> claimTask(String taskId, BlumProfile profile) {
        log.info("Claim Blum task for task id: {}", taskId);

        var promise = Promise.<String>promise();
        var payload = "{}";
        ClientUtil.getWebClient(vertx, profile)
                .postAbs(GAME_HOST + "/tasks/" + taskId + "/claim")
                .putHeaders(getHeaders(profile, payload))
                .sendBuffer(Buffer.buffer(payload))
                .onSuccess((response) -> {
                    if (!StatusCode.SUCCESS.equals(response.statusCode())) {
                        log.error("Failed to claim Blum task for task id: {} with response: {}", taskId, response.bodyAsString());
                        promise.fail("Failed to claim Blum task");
                        return;
                    }

                    log.info("Blum task: {} claimed successfully for phone: {}", taskId, profile.getPhone());
                    promise.complete(taskId);
                })
                .onFailure((err) -> {
                    log.error("Failed to claim Blum task for task id: {} with error: {}", taskId, err);
                    promise.fail(err);
                });

        return promise.future();
    }

    @Override
    public void playGames(String phone) {
        log.info("Play Blum games for phone: {}", phone);

        var profile = profiles.get(phone);
        log.debug("Play Blum games for phone: {} with profile: {}", phone, profile);

        if (ObjectUtils.isEmpty(profile)) {
            log.error("Profile not found for phone: {}", phone);
            return;
        }

        if (!profile.getPlayGame()) {
            log.debug("Play game is disabled for phone: {}", phone);
            return;
        }

        getAccessToken(phone, profile)
                .onSuccess((res) -> {
                    log.debug("Play Blum games for phone: {} with profile: {}", phone, res);
                    getBalance(phone, res)
                            .onSuccess((balanceRes) -> {
                                log.debug("Get balance success for phone: {}", phone);

                                // Play games
                                playGames(phone, balanceRes)
                                        .onSuccess((gameRes) -> log.debug("Play Blum games success for phone: {}", phone))
                                        .onFailure((err) -> log.error("Failed to play Blum games for phone: {}", phone, err));
                            })
                            .onFailure((err) -> log.error("Failed to get balance for phone: {}", phone, err));
                })
                .onFailure((err) -> log.error("Failed to play Blum games for phone: {}", phone, err));

    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    @Override
    public Future<BlumProfile> playGames(String phone, BlumProfile profile) {
        log.info("Play Blum games for phone: {}", phone);
        log.debug("Play Blum games for phone: {} with profile: {}", phone, profile);

        if (profile.getAvailableGames() < 1) {
            log.info("No available games for phone: {}", phone);
            return Future.succeededFuture(null);
        }

        var playGames = 0;
        int gameWillPlay = profile.getAvailableGames() > MAX_GAMES ? MAX_GAMES : profile.getAvailableGames();
        var promise = Promise.<BlumProfile>promise();

        for (var i = 0; i < gameWillPlay; i++) {
            log.debug("No. {} - Play Blum game for phone: {}", (i + 1), phone);
            Future.await(playGame(phone, profile)
                    .onSuccess((gameId) -> log.debug("Blum game: {} was played successfully for phone: {}", gameId, phone))
                    .onFailure((err) -> log.error("Failed to play Blum game for phone: {}", phone, err))
            );
            log.debug("Wait for {} seconds before playing next game for phone: {}", Duration.ofMillis(NEXT_GAME_DELAY).toSeconds(), phone);
            waitForMillis(NEXT_GAME_DELAY);
            playGames++;
        }
        profile.setAvailableGames(profile.getAvailableGames() - playGames);

        profiles.put(phone, profile);
        promise.complete(profile);

        return promise.future();
    }

    @Override
    public Future<String> playGame(String phone, BlumProfile profile) {
        log.info("Play Blum game for phone: {}", phone);
        log.debug("Play Blum game for phone: {} with profile: {}", phone, profile);

        var payload = "{}";
        var promise = Promise.<String>promise();
        ClientUtil.getWebClient(vertx, profile)
                .postAbs(GAME_HOST + "/game/play")
                .putHeaders(getHeaders(profile, payload))
                .sendBuffer(Buffer.buffer(payload))
                .onSuccess((response) -> {
                    if (!StatusCode.SUCCESS.equals(response.statusCode())) {
                        log.error("Failed to play Blum game for phone: {} with response: {}", phone, response.bodyAsString());
                        promise.fail("Failed to play Blum game");
                        return;
                    }

                    var body = response.bodyAsJsonObject();
                    log.info("Play game response: {}", body);

                    final var gameId = body.getString("gameId");

                    waitForMillis(GAME_DELAY);
                    log.debug("Wait for {} seconds before playing game for phone: {}", Duration.ofMillis(GAME_DELAY).toSeconds(), phone);

                    var claimGamePayload = new JsonObject();
                    claimGamePayload.put("gameId", gameId);
                    var points = RandomUtil.randomInt(MIN_POINTS, MAX_POINTS);
                    claimGamePayload.put("points", points);

                    ClientUtil.getWebClient(vertx, profile)
                            .postAbs(GAME_HOST + "/game/claim")
                            .putHeaders(getHeaders(profile, claimGamePayload))
                            .sendJsonObject(claimGamePayload)
                            .onSuccess((claimResponse) -> {
                                if (!StatusCode.SUCCESS.equals(claimResponse.statusCode())) {
                                    log.error("Failed to claim Blum game for phone: {} with response: {}", phone, claimResponse.bodyAsString());
                                    promise.fail("Failed to claim Blum game");
                                    return;
                                }

                                log.debug("Blum game: {} claimed successfully for phone: {}. Total points: {}", gameId, phone, points);
                                promise.complete(gameId);
                            })
                            .onFailure((claimErr) -> {
                                log.error("Failed to claim Blum game for phone: {} with error: {}", phone, claimErr);
                                promise.fail(claimErr);
                            });
                })
                .onFailure((err) -> {
                    log.error("Failed to play Blum game for phone: {} with error: {}", phone, err);
                    promise.fail(err);
                });

        return promise.future();
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private MultiMap getHeaders() {
        final var headers = MultiMap.caseInsensitiveMultiMap();
        headers.add("accept", "application/json, text/plain, */*");
        headers.add("user-agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/125.0.0.0 Safari/537.36 Edg/125.0.0.0");
        headers.add("content-type", "application/json");
        headers.add("origin", "https://telegram.blum.codes");
        headers.add("x-requested-with", "org.telegram.messenger");
        headers.add("sec-fetch-site", "same-site");
        headers.add("sec-fetch-mode", "cors");
        headers.add("sec-fetch-dest", "empty");
        headers.add("referer", "https://telegram.blum.codes/");
        headers.add("accept-encoding", "gzip, deflate");
        headers.add("accept-language", "en,en-US;q=0.9");
        return headers;
    }

    private MultiMap getHeaders(String content) {
        final var headers = getHeaders();
        headers.add("content-length", String.valueOf(content.length()));
        return headers;
    }

    private MultiMap getHeaders(BlumProfile profile) {
        final var headers = getHeaders();
        headers.add("Authorization", "Bearer " + profile.getAccessToken());
        return headers;
    }

    private MultiMap getHeaders(BlumProfile profile, String payload) {
        final var headers = getHeaders(profile);
        headers.add("content-length", String.valueOf(payload.length()));
        return headers;
    }

    private MultiMap getHeaders(BlumProfile profile, JsonObject payload) {
        final var headers = getHeaders(profile);
        headers.add("content-length", String.valueOf(payload.toString().length()));
        return headers;
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    // Default accessToken lifetime is 60 minutes
    // But we set it to 50 minutes to make sure it's still valid when we use it
    private void appendAccessToken(String token, BlumProfile profile) {
        profile.setAccessToken(token);
        profile.setAccessExpiredAt(System.currentTimeMillis() + Duration.ofMinutes(50).toMillis());
    }

    // Default refreshToken lifetime is 24 hours
    // But we set it to 20 hours to make sure it's still valid when we use it
    private void appendRefreshToken(String token, BlumProfile profile) {
        profile.setRefreshToken(token);
        profile.setRefreshExpiredAt(System.currentTimeMillis() + Duration.ofHours(20).toMillis());
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    public void waitForMillis(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            log.error("Failed to wait for {} milliseconds", millis, e);
        }
    }
}
