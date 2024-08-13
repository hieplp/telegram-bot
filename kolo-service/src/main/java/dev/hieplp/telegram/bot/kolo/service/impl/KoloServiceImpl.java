package dev.hieplp.telegram.bot.kolo.service.impl;

import dev.hieplp.telegram.bot.common.constants.StatusCode;
import dev.hieplp.telegram.bot.common.model.BaseResponse;
import dev.hieplp.telegram.bot.common.util.TimeUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.kolo.config.Profile;
import dev.hieplp.telegram.bot.kolo.config.Quiz;
import dev.hieplp.telegram.bot.kolo.config.Task;
import dev.hieplp.telegram.bot.kolo.service.KoloService;
import dev.hieplp.telegram.bot.kolo.util.KoloUtil;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static dev.hieplp.telegram.bot.kolo.verticle.KoloVerticle.PROFILES;

@Slf4j
@RequiredArgsConstructor
public class KoloServiceImpl implements KoloService {

    private static final String GATEWAY_HOST = "https://kolo-web.cndcorp.net/api";
    private static final String GAME_HOST = "https://game-domain.kolo.codes/api/v1";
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
    private static final String S_READY_FOR_CLAIM = "READY_FOR_CLAIM";
    private static final String S_NOT_STARTED = "NOT_STARTED";
    private static final String T_SOCIAL_SUBSCRIPTION = "SOCIAL_SUBSCRIPTION";


    private static final String R_AUTH_TOKEN = "auth_token";
    private static final String R_EXPIRE_AT = "expire_at";
    private static final String R_ITEM = "item";
    private static final String R_ITEMS = "items";
    private static final String R_IS_AVAILABLE = "is_available";
    private static final String R_AVAILABLE_AT = "available_at";
    private static final String R_ANSWER = "answer";
    private static final String R_ANSWERS = "answers";

    private final Vertx vertx;

    @Override
    public void register(List<Profile> profiles) {
        log.info("Register profiles: {}", profiles);
        profiles.forEach(profile -> PROFILES.put(profile.getId(), profile));
        log.debug("Registered profiles: {}", PROFILES);
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void claim(String id) {
        this.login(id)
                .onSuccess(res -> {
                    final var profile = PROFILES.get(id);
                    this.getQuiz(profile)
                            .onSuccess(isAvailable -> {
                                if (!isAvailable) {
                                    log.info("Quiz is not available");
                                    return;
                                }

                                this.getQuizList(profile)
                                        .onSuccess(quizzList -> {
                                            this.saveQuizAnswer(profile, quizzList)
                                                    .onSuccess(saveRes -> log.info("Save quiz answer successfully"))
                                                    .onFailure(err -> log.error("Save quiz answer failed: ", err));
                                        })
                                        .onFailure(err -> {
                                            log.error("Get quiz list failed: ", err);
                                        });
                            })
                            .onFailure(err -> {
                                log.error("Get quiz failed: ", err);
                            });
                })
                .onFailure(err -> log.error("Login failed: ", err));
    }

    @Override
    public Future<Boolean> getQuiz(Profile profile) {
        log.info("Get quiz for profile: {}", profile);

        if (profile.canNotClaim()) {
            return Future.succeededFuture(false);
        }

        return Future.future(promise -> {
            WebUtil.get(vertx, GATEWAY_HOST + "/quiz", profile, KoloUtil.getHeaders(profile))
                    .onSuccess(buffer -> {
                        log.debug("Get quiz successfully: {}", buffer);
                        var data = KoloUtil.toData(buffer);

                        //
                        var item = data.getJsonObject(R_ITEM);

                        //
                        if (item.containsKey(R_AVAILABLE_AT) && Objects.nonNull(item.getValue(R_AVAILABLE_AT))) {
                            var availableAtAsStr = item.getString(R_AVAILABLE_AT);
                            var availableAt = TimeUtil.toMillis(availableAtAsStr);
                            profile.setNextClaimedAt(availableAt);

                            //
                            this.save(profile);
                        }

                        //
                        var isAvailable = item.getBoolean(R_IS_AVAILABLE);
                        promise.complete(isAvailable);
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<List<Quiz>> getQuizList(Profile profile) {
        log.info("Get quiz list for profile: {}", profile);
        return Future.future(promise -> {
            WebUtil.get(vertx, GATEWAY_HOST + "/quiz-list", profile, KoloUtil.getHeaders(profile))
                    .onSuccess(buffer -> {
                        final var data = KoloUtil.toData(buffer);
                        log.debug("Get quiz list successfully: {}", data);

                        final var list = new ArrayList<Quiz>();
                        final var items = data.getJsonArray(R_ITEMS);
                        items.forEach(js -> {
                            var item = (JsonObject) js;

                            final var id = item.getInteger(R_ID);

                            final var answers = item.getJsonArray(R_ANSWER);
                            final var firstAnswer = answers.getBoolean(0);

                            list.add(Quiz.builder()
                                    .id(id)
                                    .answer(firstAnswer)
                                    .build());
                        });

                        promise.complete(list);
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> saveQuizAnswer(Profile profile, List<Quiz> answers) {
        log.info("Save quiz answer for profile: {}", profile);
        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();
            payload.put(R_ANSWERS, answers);

            // Prepare headers
            var headers = KoloUtil.getHeaders(profile, payload);

            // Send request
            WebUtil.post(vertx, GATEWAY_HOST + "/quiz-save", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Save quiz answer successfully: {}", buffer);
                        // Update next claimed at
                        profile.setNextClaimedAt(System.currentTimeMillis() + Duration.ofHours(3).toMillis());
                        this.save(profile);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Profile> getBalance(Profile profile) {
        return Future.future(promise -> {
            log.info("Get balance for profile: {}", profile);
            var headers = KoloUtil.getHeaders(profile);
            WebUtil.get(vertx, GAME_HOST + "/user/balance", profile, headers)
                    .onSuccess(buffer -> {
                        var data = KoloUtil.toData(buffer);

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

        // If farming not started, return
        if (profile.farmingNotStarted()) {
            return Future.succeededFuture();
        }

        //
        return Future.future(promise -> {
            var payload = new JsonObject();
            var headers = KoloUtil.getHeaders(profile, payload);
            WebUtil.post(vertx, GAME_HOST + "/farming/claim", profile, headers, payload)
                    .onSuccess(buffer -> {
                        var data = KoloUtil.toData(buffer);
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
            var headers = KoloUtil.getHeaders(profile, payload);
            WebUtil.post(vertx, GAME_HOST + "/farming/start", profile, headers, payload)
                    .onSuccess(buffer -> {
                        var data = KoloUtil.toData(buffer);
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
        this.login(id)
                .onSuccess(res -> {
                    final var profile = PROFILES.get(id);

                    // Check if you can check in
                    if (profile.canNotCheckin()) {
                        log.info("Can't checkin yet");
                        return;
                    }

                    // Get checkin status
                    this.getCheckinStatus(profile)
                            .onSuccess(status -> {
                                if (!status) {
                                    log.info("Already checked in");
                                    return;
                                }

                                // Claim checkin
                                this.claimCheckin(profile)
                                        .onSuccess(checkinRes -> log.info("Checkin successfully"))
                                        .onFailure(err -> log.error("Checkin failed: ", err));
                            })
                            .onFailure(err -> log.error("Get checkin status failed: ", err));
                })
                .onFailure(err -> log.error("Login failed: ", err));
    }

    @Override
    public Future<Boolean> getCheckinStatus(Profile profile) {
        return Future.future(promise -> {
            var headers = KoloUtil.getHeaders(profile);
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
            var headers = KoloUtil.getHeaders(profile, payload);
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
        this.login(id)
                .onSuccess(res -> {
                    final var profile = PROFILES.get(id);
                    // Get tasks
                    this.getTasks(profile)
                            .onSuccess(tasks -> {
                                tasks.forEach(task -> {
                                    switch (task.getStatus()) {
                                        case S_READY_FOR_CLAIM:
                                            log.info("Task: {} is ready for claim", task.getTaskId());
                                            claimTask(profile, task.getTaskId())
                                                    .onSuccess(clRes -> log.info("Claim task: {} successfully", task.getTaskId()))
                                                    .onFailure(err -> log.error("Claim task failed: ", err));
                                            break;
                                        case S_NOT_STARTED:
                                            log.info("Task: {} is not started", task.getTaskId());
                                            startTask(profile, task.getTaskId())
                                                    .onSuccess(stRes -> {
                                                        log.info("Start task successfully");
                                                        claimTask(profile, task.getTaskId())
                                                                .onSuccess(clRes -> log.info("Claim task: {} successfully after start", task.getTaskId()))
                                                                .onFailure(err -> log.error("Claim task failed after start: ", err));
                                                    })
                                                    .onFailure(err -> log.error("Start task failed: ", err));
                                            break;
                                        default:
                                            log.info("Task: {} is not ready for claim", task.getTaskId());
                                            return;
                                    }
                                });
                            })
                            .onFailure(err -> log.error("Get tasks failed: ", err));
                });
    }

    @Override
    public Future<List<Task>> getTasks(Profile profile) {
        log.info("Get tasks for profile: {}", profile);
        return Future.future(promise -> {
            var headers = KoloUtil.getHeaders(profile);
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
            var headers = KoloUtil.getHeaders(profile, payload);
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
            var headers = KoloUtil.getHeaders(profile, payload);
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
    public Future<Void> login(String id) {
        log.info("Login with id: {}", id);

        var profile = PROFILES.get(id);

        if (profile.isAccessTokenValid()) {
            return Future.succeededFuture();
        }

        return Future.future(promise -> {
            var replacedQueryId = profile.getQueryId()
                    .replaceAll("=", "%3D")
                    .replaceAll("&", "%26");
            WebUtil.get(vertx, GATEWAY_HOST + "/auth?init_data=" + replacedQueryId, profile, KoloUtil.getHeaders())
                    .onSuccess(res -> {
                        log.debug("Login successfully: {}", res);

                        final var data = KoloUtil.toData(res);

                        //
                        final var token = data.getString(R_AUTH_TOKEN);
                        profile.setAccessToken(token);

                        //
                        final var expireAtAsStr = data.getString(R_EXPIRE_AT);
                        final var expireAt = TimeUtil.toMillis(expireAtAsStr);
                        profile.setAccessExpiredAt(expireAt);

                        //
                        this.save(profile);

                        // Complete promise
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
//
//        final var profile = PROFILES.get(id);
//
//        if (profile.isAccessTokenValid()) {
//            return Future.succeededFuture();
//        }
//
//        // Renew refresh token if expired
//        if (profile.isRefreshTokenExpired()) {
//            return this.renewRefreshToken(profile);
//        }
//
//        // Renew access token if expired
//        return this.renewAccessToken(profile);
    }

    @Override
    public Future<Void> renewRefreshToken(Profile profile) {
        log.debug("Renew refresh token for profile: {}", profile);
        return Future.future(promise -> {
            var payload = new JsonObject().put(R_QUERY, profile.getQueryId());
            var header = KoloUtil.getHeaders(payload);
            WebUtil.post(vertx, GATEWAY_HOST + "/auth/provider/PROVIDER_TELEGRAM_MINI_APP", profile, header, payload)
                    .onSuccess(res -> {
                        log.debug("Renew refresh token successfully: {}", res);
                        final var data = KoloUtil.toData(res);
                        final var token = data.getJsonObject(R_TOKEN);
                        this.appendToken(profile, token);
                        this.save(profile);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> renewAccessToken(Profile profile) {
        log.debug("Renew access token for profile: {}", profile);
        return Future.future(promise -> {
            var payload = new JsonObject()
                    .put(R_REFRESH, profile.getRefreshToken());
            var headers = KoloUtil.getHeaders(payload);
            WebUtil.post(vertx, GATEWAY_HOST + "/auth/refresh", profile, headers, payload)
                    .onSuccess(res -> {
                        log.debug("Renew access token successfully: {}", res);
                        final var data = KoloUtil.toData(res);
                        this.appendToken(profile, data);
                        this.save(profile);
                        promise.complete();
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
