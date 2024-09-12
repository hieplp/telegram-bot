package dev.hieplp.telegram.bot.blum.service.impl;

import dev.hieplp.telegram.bot.blum.config.Profile;
import dev.hieplp.telegram.bot.blum.config.Task;
import dev.hieplp.telegram.bot.blum.service.BlumService;
import dev.hieplp.telegram.bot.blum.util.BlumUtil;
import dev.hieplp.telegram.bot.common.constants.StatusCode;
import dev.hieplp.telegram.bot.common.model.BaseResponse;
import dev.hieplp.telegram.bot.common.service.ConfigService;
import dev.hieplp.telegram.bot.common.service.impl.ConfigServiceImpl;
import dev.hieplp.telegram.bot.common.util.RandomUtil;
import dev.hieplp.telegram.bot.common.util.ThreadUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import static dev.hieplp.telegram.bot.blum.verticle.BlumVerticle.PROFILES;

@Slf4j
@RequiredArgsConstructor
public class BlumServiceImpl implements BlumService {

    private static final String GATEWAY_HOST = "https://user-domain.blum.codes/api/v1";
    private static final String GAME_HOST = "https://game-domain.blum.codes/api/v1";
    private static final String R_QUERY = "query";
    private static final String R_ACCESS = "access";
    private static final String R_REFRESH = "refresh";
    private static final String R_TOKEN = "token";
    private static final String R_FARMING = "farming";
    private static final String R_END_TIME = "endTime";
    private static final String R_PLAY_PASSES = "playPasses";
    private static final String R_ID = "id";
    private static final String R_TITLE = "title";
    private static final String R_TYPE = "type";
    private static final String R_STATUS = "status";
    private static final String R_TASKS = "tasks";
    private static final String R_GAME_ID = "gameId";
    private static final String R_POINTS = "points";

    private static final String S_READY_FOR_CLAIM = "READY_FOR_CLAIM";
    private static final String S_NOT_STARTED = "NOT_STARTED";

    private static final String T_SOCIAL_SUBSCRIPTION = "SOCIAL_SUBSCRIPTION";

    private static final int MIN_POINTS = 250;
    private static final int MAX_POINTS = 300;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private final Vertx vertx;

    private final ConfigService configService = new ConfigServiceImpl();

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
    public void claim(String id) {
        log.info("Claim for profile: {}", id);

        //
        var profile = Future.await(this.login(id));

        // Check if you can claim
        if (profile.canNotClaim()) {
            log.info("Can't claim yet");
            return;
        }

        // Get balance
        profile = Future.await(this.getBalance(profile));

        // Check if you can claim
        if (profile.canNotClaim()) {
            log.warn("Still can't claim yet");
            return;
        }

        // Claim farming
        if (profile.farmingStarted()) {
            Future.await(this.claimFarming(profile)
                    .onSuccess(res -> log.info("Claim farming successfully with result: {}", res))
                    .onFailure(err -> log.error("Claim farming failed: ", err)));
        }

        // Start farming
        Future.await(this.startFarming(profile)
                .onSuccess(res -> log.info("Start farming successfully with result: {}", res))
                .onFailure(err -> log.error("Start farming failed: ", err)));
    }

    @Override
    public Future<Profile> getBalance(Profile profile) {
        return Future.future(promise -> {
            log.info("Get balance for profile: {}", profile);
            var headers = BlumUtil.getHeaders(profile);
            WebUtil.get(vertx, GAME_HOST + "/user/balance", profile, headers)
                    .onSuccess(buffer -> {
                        var data = BlumUtil.toData(buffer);

                        // Update balance
                        if (data.containsKey(R_FARMING)) {
                            var farming = data.getJsonObject(R_FARMING);
                            if (farming.containsKey(R_END_TIME)) {
                                var endTime = farming.getLong(R_END_TIME);
                                profile.setNextClaimedAt(endTime);
                            } else {
                                profile.setNextClaimedAt(0L);
                            }
                        }

                        if (data.containsKey(R_PLAY_PASSES)) {
                            var playPasses = data.getInteger(R_PLAY_PASSES);
                            profile.setPlayPasses(playPasses);
                        }

                        this.save(profile);

                        promise.complete(profile);
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> claimFarming(Profile profile) {
        log.info("Claim farming for profile: {}", profile);
        return Future.future(promise -> {
            var payload = new JsonObject();
            var headers = BlumUtil.getHeaders(profile, payload);
            WebUtil.post(vertx, GAME_HOST + "/farming/claim", profile, headers, payload)
                    .onSuccess(buffer -> {
                        var data = BlumUtil.toData(buffer);
                        log.debug("Claim farming successfully: {}", data);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Profile> startFarming(Profile profile) {
        return Future.future(promise -> {
            var payload = new JsonObject();
            var headers = BlumUtil.getHeaders(profile, payload);
            WebUtil.post(vertx, GAME_HOST + "/farming/start", profile, headers, payload)
                    .onSuccess(buffer -> {
                        var data = BlumUtil.toData(buffer);
                        log.debug("Start farming successfully: {}", data);

                        // Update next claimed at
                        var endTime = data.getLong(R_END_TIME);
                        profile.setNextClaimedAt(endTime);

                        // Save profile
                        this.save(profile);

                        promise.complete(profile);
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void checkin(String id) {
        log.info("Checkin for profile: {}", id);

        //
        var profile = Future.await(this.login(id));

        // Check if user can check in
        if (profile.canNotCheckin()) {
            log.warn("{}: Can't checkin yet. Next checkin at: {}", profile.getId(), profile.getNextCheckinAt());
            return;
        }

        // Get checkin status
        var status = Future.await(this.getCheckinStatus(profile)
                .onSuccess(res -> log.info("Get checkin status successfully with result: {}", res))
                .onFailure(err -> log.error("Get checkin status failed: ", err)));

        //
        if (!status) {
            log.info("Already checked in");
            return;
        }

        // Claim checkin
        this.claimCheckin(profile)
                .onSuccess(res -> log.info("Claim checkin successfully with result: {}", res))
                .onFailure(err -> log.error("Claim checkin failed: ", err));
    }

    @Override
    public Future<Boolean> getCheckinStatus(Profile profile) {
        return Future.future(promise -> {
            var headers = BlumUtil.getHeaders(profile);
            WebUtil.get(vertx, GAME_HOST + "/daily-reward?offset=-420", profile, headers)
                    .onSuccess(buffer -> {
                        promise.complete(true);
                    })
                    .onFailure(err -> {
                        log.error("Get checkin status failed: ", err);
                        var res = new BaseResponse(err.getMessage());
                        if (StatusCode.NOT_FOUND.equals(res.getStatusCode())) {
                            profile.setNextCheckinAt(System.currentTimeMillis() + Duration.ofHours(12).toMillis());
                            this.save(profile);
                        }
                        promise.complete(false);
                    });
        });
    }

    @Override
    public Future<Void> claimCheckin(Profile profile) {
        return Future.future(promise -> {
            var payload = new JsonObject();
            var headers = BlumUtil.getHeaders(profile, payload);
            WebUtil.post(vertx, GAME_HOST + "/daily-reward?offset=-420", profile, headers, payload)
                    .onSuccess(res -> {
                        log.debug("Claim checkin successfully: {}", res);
                        profile.setNextCheckinAt(System.currentTimeMillis() + Duration.ofHours(12).toMillis());
                        this.save(profile);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void claimTasks(String id) {
        log.info("Claim tasks for profile: {}", id);

        //
        var profile = Future.await(this.login(id));

        //
        var tasks = Future.await(this.getTasks(profile));
        tasks.forEach(task -> {
            if (!S_NOT_STARTED.equals(task.getStatus()) && !S_READY_FOR_CLAIM.equals(task.getStatus())) {
                log.info("Task: {} is not ready for claim", task.getTaskId());
                return;
            }

            //
            log.info("Task: {} is ready for claim", task.getTaskId());

            //
            if (S_NOT_STARTED.equals(task.getStatus())) {
                log.info("Task: {} is not started", task.getTaskId());
                Future.await(this.startTask(profile, task.getTaskId())
                        .onSuccess(res -> log.info("Start task: {} successfully", task.getTaskId()))
                        .onFailure(err -> log.error("Start task failed: ", err)));
            }

            //
            Future.await(this.claimTask(profile, task.getTaskId())
                    .onSuccess(res -> log.info("Claim task: {} successfully", task.getTaskId()))
                    .onFailure(err -> log.error("Claim task failed: ", err)));
        });
    }

    @Override
    public Future<List<Task>> getTasks(Profile profile) {
        log.info("Get tasks for profile: {}", profile);
        return Future.future(promise -> {
            var headers = BlumUtil.getHeaders(profile);
            WebUtil.get(vertx, GAME_HOST + "/tasks", profile, headers)
                    .onSuccess(buffer -> {
                        final var data = new JsonArray(buffer);
                        log.debug("Get tasks successfully: {}", data);

                        final var list = new ArrayList<Task>();
                        for (var datum : data) {
                            final var parentTask = (JsonObject) datum;
                            final var tasks = parentTask.getJsonArray(R_TASKS);
                            for (var taskObj : tasks) {
                                final var task = (JsonObject) taskObj;

                                final var taskId = task.getString(R_ID);
                                final var title = task.getString(R_TITLE);
                                final var type = task.getString(R_TYPE);
                                final var status = task.getString(R_STATUS);

                                if (!T_SOCIAL_SUBSCRIPTION.equals(type)) {
                                    log.debug("Task: {} is not social subscription", title);
                                    continue;
                                }

                                switch (status) {
                                    case S_READY_FOR_CLAIM:
                                    case S_NOT_STARTED:
                                        list.add(Task.builder()
                                                .taskId(taskId)
                                                .status(status)
                                                .build());
                                        break;
                                    default:
                                        log.debug("Task: {} is not ready for claim", title);
                                        break;
                                }
                            }
                        }

                        promise.complete(list);
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> claimTask(Profile profile, String taskId) {
        log.info("Claim task: {} for profile: {}", taskId, profile);
        return Future.future(promise -> {
            var payload = new JsonObject();
            var headers = BlumUtil.getHeaders(profile, payload);
            WebUtil.post(vertx, GAME_HOST + "/tasks/" + taskId + "/claim", profile, headers, payload)
                    .onSuccess(res -> {
                        log.debug("Claim task successfully: {}", res);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> startTask(Profile profile, String taskId) {
        log.info("Start task: {} for profile: {}", taskId, profile);
        return Future.future(promise -> {
            var payload = new JsonObject();
            var headers = BlumUtil.getHeaders(profile, payload);
            WebUtil.post(vertx, GAME_HOST + "/tasks/" + taskId + "/start", profile, headers, payload)
                    .onSuccess(res -> {
                        log.debug("Start task successfully: {}", res);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void playAllGames(String id) {
        log.info("Play all games for profile: {}", id);

        //
        var profile = Future.await(this.login(id));

        //
        profile = Future.await(this.getBalance(profile));

        //
        if (profile.getPlayPasses() == 0) {
            log.info("No play passes left");
            return;
        }

        //
        for (var i = 0; i < profile.getPlayPasses(); i++) {
            // Start game
            var gameId = Future.await(this.playGame(profile)
                    .onSuccess(res -> log.info("Play game successfully with result: {}", res))
                    .onFailure(err -> log.error("Play game failed: ", err)));

            // Wait for a while
            ThreadUtil.sleepSeconds(30);

            // Claim game
            Future.await(this.claimGame(profile, gameId)
                    .onSuccess(res -> log.info("Claim game successfully with result: {}", res))
                    .onFailure(err -> log.error("Claim game failed: ", err)));

            // Wait for a while
            ThreadUtil.sleepSeconds(10);
        }

        // Save profile
        profile.setPlayPasses(0);
        this.save(profile);
        log.info("All games played successfully for profile: {}", profile.getId());
    }

    @Override
    public Future<String> playGame(Profile profile) {
        log.info("Play game for profile: {}", profile.getId());
        return Future.future(promise -> {
            var payload = new JsonObject();
            var headers = BlumUtil.getHeaders(profile, payload);
            WebUtil.post(vertx, GAME_HOST + "/game/play", profile, headers, payload)
                    .onSuccess(res -> {
                        log.debug("Play game successfully: {}", res);
                        var data = BlumUtil.toData(res);
                        var gameId = data.getString(R_GAME_ID);
                        promise.complete(gameId);
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> claimGame(Profile profile, String gameId) {
        log.info("Claim game: {} for profile: {}", gameId, profile);
        return Future.future(promise -> {
            //
            var payload = new JsonObject()
                    .put(R_GAME_ID, gameId)
                    .put(R_POINTS, RandomUtil.randomInt(MIN_POINTS, MAX_POINTS));
            //
            var headers = BlumUtil.getHeaders(profile, payload);
            //
            WebUtil.post(vertx, GAME_HOST + "/game/claim", profile, headers, payload)
                    .onSuccess(res -> {
                        log.debug("Claim game successfully: {}", res);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public Future<Profile> login(String id) {
        log.info("Login with id: {}", id);

        final var profile = PROFILES.get(id);

        if (profile.isAccessTokenValid()) {
            return Future.succeededFuture(profile);
        }

        // Renew refresh token if expired
        if (profile.isRefreshTokenExpired()) {
            return this.renewRefreshToken(profile);
        }

        // Renew access token if expired
        return this.renewAccessToken(profile);
    }

    @Override
    public Future<Profile> renewRefreshToken(Profile profile) {
        log.debug("Renew refresh token for profile: {}", profile);
        return Future.future(promise -> {
            var payload = new JsonObject().put(R_QUERY, profile.getQueryId());
            var header = BlumUtil.getHeaders(payload);
            WebUtil.post(vertx, GATEWAY_HOST + "/auth/provider/PROVIDER_TELEGRAM_MINI_APP", profile, header, payload)
                    .onSuccess(res -> {
                        log.debug("Renew refresh token successfully: {}", res);
                        final var data = BlumUtil.toData(res);

                        //
                        final var token = data.getJsonObject(R_TOKEN);
                        this.appendToken(profile, token);

                        //
                        this.save(profile);

                        //
                        promise.complete(profile);
                    })
                    .onFailure(err -> {
                        log.error("Renew refresh token failed: ", err);

                        var res = new BaseResponse(err.getMessage());
                        if (StatusCode.INTERNAL_SERVER_ERROR.equals(res.getStatusCode())
                                && res.getBody().toString().contains("InvalidArgument")) {
                            log.warn("Profile: {} is invalid", profile.getId());
                            PROFILES.remove(profile.getId());
                        }

                        promise.fail(err);
                    });
        });
    }

    @Override
    public Future<Profile> renewAccessToken(Profile profile) {
        log.debug("Renew access token for profile: {}", profile);
        return Future.future(promise -> {
            var payload = new JsonObject()
                    .put(R_REFRESH, profile.getRefreshToken());
            var headers = BlumUtil.getHeaders(payload);
            WebUtil.post(vertx, GATEWAY_HOST + "/auth/refresh", profile, headers, payload)
                    .onSuccess(res -> {
                        log.debug("Renew access token successfully: {}", res);
                        final var data = BlumUtil.toData(res);
                        this.appendToken(profile, data);
                        this.save(profile);
                        promise.complete(profile);
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private void save(Profile profile) {
        PROFILES.put(profile.getId(), profile);
        log.debug("Saved profile: {}", profile);
    }

    private void appendToken(Profile profile, JsonObject data) {
        final var accessToken = data.getString(R_ACCESS);
        profile.setAccessToken(accessToken);
        profile.setAccessExpiredAt(System.currentTimeMillis() + Duration.ofMinutes(50).toMillis());

        final var refreshToken = data.getString(R_REFRESH);
        profile.setRefreshToken(refreshToken);
        profile.setRefreshExpiredAt(System.currentTimeMillis() + Duration.ofHours(20).toMillis());
    }

}
