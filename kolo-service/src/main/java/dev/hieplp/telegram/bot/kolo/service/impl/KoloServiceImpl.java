package dev.hieplp.telegram.bot.kolo.service.impl;

import dev.hieplp.telegram.bot.common.constants.StatusCode;
import dev.hieplp.telegram.bot.common.model.BaseResponse;
import dev.hieplp.telegram.bot.common.service.ConfigService;
import dev.hieplp.telegram.bot.common.service.impl.ConfigServiceImpl;
import dev.hieplp.telegram.bot.common.util.TimeUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.kolo.config.CheckIn;
import dev.hieplp.telegram.bot.kolo.config.Profile;
import dev.hieplp.telegram.bot.kolo.config.Quiz;
import dev.hieplp.telegram.bot.kolo.service.KoloService;
import dev.hieplp.telegram.bot.kolo.util.KoloUtil;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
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

    private static final String HOST = "https://kolo-web.cndcorp.net/api";

    private static final String R_ID = "id";
    private static final String R_AUTH_TOKEN = "auth_token";
    private static final String R_EXPIRE_AT = "expire_at";
    private static final String R_ITEM = "item";
    private static final String R_ITEMS = "items";
    private static final String R_IS_AVAILABLE = "is_available";
    private static final String R_AVAILABLE_AT = "available_at";
    private static final String R_IS_CLAIMED = "is_claimed";
    private static final String R_ANSWER = "answer";
    private static final String R_ANSWERS = "answers";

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
                log.debug("New profile: {}", baseProfile);
                var profile = new Profile(baseProfile);
                PROFILES.put(profile.getId(), profile);
            }
        });
        log.debug("Profiles: {}", PROFILES);
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void claim(String id) {
        this.login(id).onSuccess(profile -> {
            this.getQuiz(profile).onSuccess(isAvailable -> {
                if (!isAvailable) {
                    log.info("Quiz is not available");
                    return;
                }

                this.getQuizList(profile).onSuccess(quizzList -> {
                    this.saveQuizAnswer(profile, quizzList)
                            .onSuccess(saveRes -> log.info("Save quiz answer successfully"))
                            .onFailure(err -> log.error("Save quiz answer failed: ", err));
                }).onFailure(err -> log.error("Get quiz list failed: ", err));
            }).onFailure(err -> log.error("Get quiz failed: ", err));
        }).onFailure(err -> log.error("Login failed: ", err));
    }

    @Override
    public Future<Boolean> getQuiz(Profile profile) {
        log.info("Get quiz for profile: {}", profile);

        if (profile.canNotClaim()) {
            return Future.succeededFuture(false);
        }

        return Future.future(promise -> {
            WebUtil.get(vertx, HOST + "/quiz", profile, KoloUtil.getHeaders(profile))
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
            WebUtil.get(vertx, HOST + "/quiz-list", profile, KoloUtil.getHeaders(profile))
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
            WebUtil.post(vertx, HOST + "/quiz-save", profile, headers, payload)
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

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void checkin(String id) {
        this.login(id).onSuccess(profile -> {
            this.getCheckinStatus(profile).onSuccess(checkIn -> {
                //
                if (!checkIn.isAvailable()) {
                    return;
                }

                this.initTask(profile, checkIn.getTaskId()).onSuccess(initRes -> {
                    log.info("Init task successfully");
                    this.claimTask(profile, checkIn.getTaskId())
                            .onSuccess(claimRes -> {
                                log.info("Claim checkin successfully");
                                profile.setNextCheckinAt(System.currentTimeMillis() + Duration.ofHours(12).toMillis());
                                this.save(profile);
                            })
                            .onFailure(err -> log.error("Claim checkin failed: ", err));
                }).onFailure(err -> log.error("Init task failed: ", err));
            }).onFailure(err -> log.error("Get checkin status failed: ", err));
        }).onFailure(err -> log.error("Login failed: ", err));
    }

    @Override
    public Future<CheckIn> getCheckinStatus(Profile profile) {
        log.info("Get checkin status for profile: {}", profile);

        if (profile.canNotCheckin()) {
            return Future.succeededFuture(CheckIn.builder()
                    .available(false)
                    .build());
        }

        return Future.future(promise -> {
            WebUtil.get(vertx, HOST + "/daily-reward", profile, KoloUtil.getHeaders(profile))
                    .onSuccess(buffer -> {
                        log.debug("Get checkin status successfully: {}", buffer);
                        var data = KoloUtil.toData(buffer);

                        //
                        var item = data.getJsonObject(R_ITEM);

                        //
                        if (item.containsKey(R_AVAILABLE_AT) && Objects.nonNull(item.getValue(R_AVAILABLE_AT))) {
                            var availableAtAsStr = item.getString(R_AVAILABLE_AT);
                            var availableAt = TimeUtil.toMillis(availableAtAsStr);
                            profile.setNextCheckinAt(availableAt);

                            //
                            this.save(profile);
                        }

                        //
                        var taskId = item.getInteger(R_ID);
                        var isAvailable = item.getBoolean(R_IS_AVAILABLE);
                        var isClaimed = item.getBoolean(R_IS_CLAIMED);
                        promise.complete(CheckIn.builder()
                                .taskId(taskId)
                                .available(isAvailable)
                                .claimed(isClaimed)
                                .build());
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> initTask(Profile profile, Integer taskId) {
        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            payload.put(R_ID, taskId);
            //
            var headers = KoloUtil.getHeaders(profile, payload);
            //
            WebUtil.post(vertx, HOST + "/task-init", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Init task successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> claimTask(Profile profile, Integer taskId) {
        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            payload.put(R_ID, taskId);
            //
            var headers = KoloUtil.getHeaders(profile, payload);
            //
            WebUtil.post(vertx, HOST + "/task-claim", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Claim task successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public Future<Profile> login(String id) {
        log.info("Login with id: {}", id);

        var profile = PROFILES.get(id);

        if (profile.isAccessTokenValid()) {
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            var replacedQueryId = profile.getQueryId()
                    .replaceAll("=", "%3D")
                    .replaceAll("&", "%26");
            WebUtil.get(vertx, HOST + "/auth?init_data=" + replacedQueryId, profile, KoloUtil.getHeaders())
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
                        promise.complete(profile);
                    })
                    .onFailure(err -> {
                        log.error("Login failed: ", err);

                        var res = new BaseResponse(err.getMessage());
                        if (StatusCode.UNAUTHORIZED.equals(res.getStatusCode())) {
                            log.warn("Remove profile: {} because of unauthorized", profile.getId());
                            PROFILES.remove(profile.getId());
                        }

                        promise.fail(err);
                    });
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private void save(Profile profile) {
        PROFILES.put(profile.getId(), profile);
        log.debug("Saved profile: {}", profile);
    }

}
