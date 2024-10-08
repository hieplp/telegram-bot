package dev.hieplp.telegram.bot.tonstation.service.impl;

import dev.hieplp.telegram.bot.common.constants.StatusCode;
import dev.hieplp.telegram.bot.common.exception.NotFoundException;
import dev.hieplp.telegram.bot.common.model.BaseResponse;
import dev.hieplp.telegram.bot.common.service.ConfigService;
import dev.hieplp.telegram.bot.common.service.impl.ConfigServiceImpl;
import dev.hieplp.telegram.bot.common.util.ThreadUtil;
import dev.hieplp.telegram.bot.common.util.TimeUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.tonstation.config.FarmInfo;
import dev.hieplp.telegram.bot.tonstation.config.Profile;
import dev.hieplp.telegram.bot.tonstation.config.Task;
import dev.hieplp.telegram.bot.tonstation.service.TonStationService;
import dev.hieplp.telegram.bot.tonstation.util.TonStationUtil;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.List;

import static dev.hieplp.telegram.bot.tonstation.verticle.TonStationVerticle.PROFILES;


@Slf4j
public class TonStationServiceImpl implements TonStationService {

    private static final String HOST = "https://tonstation.app";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private final Vertx vertx;

    private final ConfigService configService = new ConfigServiceImpl();

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public TonStationServiceImpl(Vertx vertx) {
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
    public Future<Profile> login(String id) {
        log.info("Get user info: {}", id);

        var profile = this.getProfile(id);

        if (profile.isAccessTokenValid()) {
            return Future.succeededFuture(profile);
        }

        return this.renewRefreshToken(profile);
    }

    @Override
    public Future<Profile> renewRefreshToken(Profile profile) {
        return Future.future(promise -> {
            log.info("Renew refresh token with profile: {}", profile.getId());

            var payload = new JsonObject();
            payload.put("initData", profile.getQueryId());

            var headers = TonStationUtil.getHeaders(payload);

            var url = HOST + "/userprofile/api/v1/users/auth";

            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Renew refresh token successfully: {}", buffer);

                        var data = new JsonObject(buffer);

                        var accessToken = data.getString("accessToken");
                        var lifetimeAccessToken = data.getLong("lifetimeAccessToken", 3600000L);
                        profile.setAccessToken(accessToken);
                        profile.setAccessExpiredAt(System.currentTimeMillis() + lifetimeAccessToken);

                        var refreshToken = data.getString("refreshToken");
                        var lifetimeRefreshToken = data.getLong("lifetimeRefreshToken", 86400000L);
                        profile.setRefreshToken(refreshToken);
                        profile.setRefreshExpiredAt(System.currentTimeMillis() + lifetimeRefreshToken);

                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Get user info failed", throwable);

                        // Check if profile is unauthorized
                        var res = new BaseResponse(throwable.getMessage());
                        if (StatusCode.UNAUTHORIZED.equals(res.getStatusCode())) {
                            log.warn("Profile: {} is unauthorized", profile.getId());
                            PROFILES.remove(profile.getId());
                        }

                        promise.fail(throwable);
                    });
        });
    }

    @Override
    public Future<Profile> renewAccessToken(Profile profile) {
        return null;
    }

    @Override
    public Future<Profile> getUserInfo(Profile profile) {
        return Future.future(promise -> {
            log.info("Get user info with profile: {}", profile.getId());
            var headers = TonStationUtil.getHeaders(profile);
            var url = HOST + "/userprofile/api/v1/users/" + profile.getTgId() + "/by-telegram-id";
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get user info successfully: {}", buffer);
                        var data = new JsonObject(buffer);
                        profile.setTonStationId(data.getString("_id"));
                        this.save(profile);
                        promise.complete(profile);
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void farm(String id) {
        log.info("Farm with profile: {}", id);

        var profile = Future.await(this.login(id));

        if (profile.canNotClaim()) {
            log.warn("Can not claim with profile: {}", id);
            return;
        }

        var farmInfo = Future.await(this.getFarmInfo(profile));

        if (farmInfo.isStarted() && System.currentTimeMillis() > farmInfo.getNextClaimedAt()) {
            log.debug("Farm not ready with profile: {}", id);
            farmInfo.setStarted(false);
            Future.await(this.claimFarm(profile, farmInfo.getFarmId()));
        }

        if (!farmInfo.isStarted()) {
            Future.await(this.startFarm(profile));
        }

        log.info("Farm completed with profile: {}", id);
    }

    @Override
    public Future<FarmInfo> getFarmInfo(Profile profile) {
        return Future.future(promise -> {
            log.info("Check farm available with profile: {}", profile.getId());

            var headers = TonStationUtil.getHeaders(profile);

            var url = HOST + "/farming/api/v1/farming/" + profile.getTgId() + "/running";

            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Check farm available successfully: {}", buffer);

                        var data = TonStationUtil.toDataArray(buffer);
                        if (data.isEmpty()) {
                            promise.complete(FarmInfo.builder()
                                    .started(false)
                                    .build());
                            return;
                        }

                        var first = data.getJsonObject(0);

                        var timeEnd = first.getString("timeEnd");
                        profile.setNextClaimedAt(TimeUtil.toMillis(timeEnd));
                        this.save(profile);

                        promise.complete(FarmInfo.builder()
                                .started(true)
                                .nextClaimedAt(profile.getNextClaimedAt())
                                .farmId(first.getString("_id"))
                                .build());
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> claimFarm(Profile profile, String farmId) {
        return Future.future(promise -> {
            log.info("Claim farm with profile: {}, farmId: {}", profile.getId(), farmId);

            var payload = new JsonObject();
            payload.put("userId", profile.getTgId() + "");
            payload.put("taskId", farmId);

            var headers = TonStationUtil.getHeaders(profile, payload);

            var url = HOST + "/farming/api/v1/farming/claim";

            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Claim farm successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> startFarm(Profile profile) {
        return Future.future(promise -> {
            log.info("Start farm with profile: {}", profile.getId());
            //
            var payload = new JsonObject();
            payload.put("userId", profile.getTgId() + "");
            payload.put("taskId", "1");
            //
            var headers = TonStationUtil.getHeaders(profile, payload);
            //
            var url = HOST + "/farming/api/v1/farming/start";
            //
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Start farm successfully: {}", buffer);
                        profile.setNextClaimedAt(System.currentTimeMillis() + Duration.ofHours(8).toMillis());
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

        //
        tasks.forEach(task -> {
            if ("new".equalsIgnoreCase(task.getStatus())) {
                Future.await(this.startTask(profile, task));
                task.setStatus("claim");
            }

            if ("claim".equalsIgnoreCase(task.getStatus())) {
                Future.await(this.claimTask(profile, task));
            }

            ThreadUtil.sleep(5);
        });

        //
        log.info("Claimed all tasks for profile: {}", id);
    }

    @Override
    public Future<List<Task>> getTasks(Profile profile) {
        log.info("Get tasks with profile: {}", profile.getId());
        return Future.future(promise -> {
            //
            var headers = TonStationUtil.getHeaders(profile);
            //
            var url = HOST + "/quests/api/v1/quests?userId=" + profile.getTgId() + "&size=50";
            //
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get tasks successfully: {}", buffer);
                        var data = TonStationUtil.toDataArray(buffer);
                        var tasks = data.stream()
                                .map(JsonObject.class::cast)
                                .map(Task::new)
                                .toList();
                        promise.complete(tasks);
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> startTask(Profile profile, Task task) {
        return Future.future(promise -> {
            log.info("Start task with profile: {} and task: {}", profile.getId(), task.getDescription());
            //
            var payload = new JsonObject();
            payload.put("userId", profile.getTgId() + "");
            payload.put("project", task.getProject());
            payload.put("questId", task.getId());
            //
            var headers = TonStationUtil.getHeaders(profile, payload);
            //
            var url = HOST + "/quests/api/v1/start";
            //
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Start task successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> claimTask(Profile profile, Task task) {
        return Future.future(promise -> {
            log.info("Claim task with profile: {} and task: {}", profile.getId(), task.getDescription());
            //
            var payload = new JsonObject();
            payload.put("userId", profile.getTgId() + "");
            payload.put("project", task.getProject());
            payload.put("questId", task.getId());
            //
            var headers = TonStationUtil.getHeaders(profile, payload);
            //
            var url = HOST + "/quests/api/v1/claim";
            //
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Claim task successfully: {}", buffer);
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

}
