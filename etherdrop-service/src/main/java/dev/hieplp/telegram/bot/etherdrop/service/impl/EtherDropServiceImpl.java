package dev.hieplp.telegram.bot.etherdrop.service.impl;

import dev.hieplp.telegram.bot.common.constants.StatusCode;
import dev.hieplp.telegram.bot.common.exception.NotFoundException;
import dev.hieplp.telegram.bot.common.model.BaseResponse;
import dev.hieplp.telegram.bot.common.service.ConfigService;
import dev.hieplp.telegram.bot.common.service.impl.ConfigServiceImpl;
import dev.hieplp.telegram.bot.common.util.ThreadUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.etherdrop.config.Profile;
import dev.hieplp.telegram.bot.etherdrop.config.Task;
import dev.hieplp.telegram.bot.etherdrop.service.EtherDropService;
import dev.hieplp.telegram.bot.etherdrop.util.EtherDropUtil;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import static dev.hieplp.telegram.bot.etherdrop.verticle.EtherDropVerticle.PROFILES;


@Slf4j
public class EtherDropServiceImpl implements EtherDropService {

    private static final String HOST = "https://api.miniapp.dropstab.com/api";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private final Vertx vertx;

    private final ConfigService configService = new ConfigServiceImpl();

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public EtherDropServiceImpl(Vertx vertx) {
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
            log.info("Token is still valid with profile: {}", profile.getId());
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            payload.put("webAppData", profile.getQueryId());
            //
            var headers = EtherDropUtil.getHeaders(payload);
            //
            var url = HOST + "/auth/login";
            //
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Login successfully: {}", buffer);

                        var data = new JsonObject(buffer);

                        var jwt = data.getJsonObject("jwt");

                        var access = jwt.getJsonObject("access");
                        var accessToken = access.getString("token");
                        profile.setAccessToken(accessToken);
                        profile.setAccessExpiredAt(System.currentTimeMillis() + Duration.ofHours(6).toMillis());

                        this.save(profile);

                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Login failed", throwable);

                        var res = new BaseResponse(throwable.getMessage());
                        if (StatusCode.FORBIDDEN.equals(res.getStatusCode())) {
                            log.warn("Profile: {} is unauthorized", profile.getId());
                            PROFILES.remove(profile.getId());
                        }

                        promise.fail(throwable);
                    });
        });
    }

    @Override
    public Future<Profile> getUserInfo(Profile profile) {
        return Future.future(promise -> {
            log.info("Get user info with profile: {}", profile.getId());
            var headers = EtherDropUtil.getHeaders(profile);
            var url = HOST + "/user/current";
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get user info successfully: {}", buffer);

                        var data = EtherDropUtil.toData(buffer);

                        // Check if welcome bonus received
                        var welcomeBonusReceived = data.getBoolean("welcomeBonusReceived", false);
                        if (!welcomeBonusReceived) {
                            log.info("Welcome bonus not received with profile: {}", profile.getId());
                            profile.setNextCheckInAt(0L);
                        }

                        this.save(profile);

                        promise.complete(profile);
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void checkIn(String id) {
        log.info("Check in with profile: {}", id);

        var profile = Future.await(this.login(id));

        if (profile.canNotCheckIn()) {
            log.warn("Can not check in with profile: {}. NextCheckInAt: {}", id, profile.getNextCheckInAt());
            return;
        }

        profile = Future.await(this.getUserInfo(profile));

        if (profile.canNotCheckIn()) {
            log.warn("Still can not check in with profile: {}. NextCheckInAt: {}", id, profile.getNextCheckInAt());
            return;
        }

        Future.await(this.claimCheckIn(profile));
    }

    @Override
    public Future<Void> claimCheckIn(Profile profile) {
        return Future.future(promise -> {
            log.info("Claim check in with profile: {}", profile.getId());
            //
            var payload = new JsonObject();
            //
            var headers = EtherDropUtil.getHeaders(profile, payload);
            //
            var url = HOST + "/bonus/dailyBonus";
            //
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Claim check in successfully: {}", buffer);
                        profile.setLastCheckedInAt(System.currentTimeMillis());
                        profile.setNextCheckInAt(System.currentTimeMillis() + Duration.ofDays(1).toMillis());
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
            log.debug("Start task: {} for profile: {}", task.getName(), id);

            if ("NEW".equalsIgnoreCase(task.getStatus())) {
                log.debug("Task: {} is not allowed to claim", task.getName());
                Future.await(this.startTask(profile, task));
            }

            if (task.isClaimAllowed()) {
                log.debug("Task: {} is allowed to claim", task.getName());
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
            var headers = EtherDropUtil.getHeaders(profile);
            //
            var url = HOST + "/quest";
            //
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get tasks successfully: {}", buffer);
                        var data = EtherDropUtil.toDataArray(buffer);

                        var tasks = new ArrayList<Task>();
                        data
                                .stream()
                                .map(JsonObject.class::cast)
                                .forEach(questJs -> {
                                    var quests = questJs.getJsonArray("quests");
                                    tasks.addAll(quests.stream()
                                            .map(JsonObject.class::cast)
                                            .map(Task::new)
                                            .toList());
                                });

                        promise.complete(tasks);
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> startTask(Profile profile, Task task) {
        return Future.future(promise -> {
            log.info("Start task with profile: {} and task: {}", profile.getId(), task.getName());
            //
            var payload = new JsonObject();
            //
            var headers = EtherDropUtil.getHeaders(profile, payload);
            //
            var url = HOST + "/quest/" + task.getId() + "/verify";
            //
            WebUtil.put(vertx, url, profile, headers, payload)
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
            log.info("Claim task with profile: {} and task: {}", profile.getId(), task.getName());
            //
            var payload = new JsonObject();
            //
            var headers = EtherDropUtil.getHeaders(profile, payload);
            //
            var url = HOST + "/quest/" + task.getId() + "/claim";
            //
            WebUtil.put(vertx, url, profile, headers, payload)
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
