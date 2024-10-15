package dev.hieplp.telegram.bot.pitchtalk.service.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.common.constants.StatusCode;
import dev.hieplp.telegram.bot.common.model.BaseResponse;
import dev.hieplp.telegram.bot.common.util.ThreadUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.pitchtalk.common.model.FarmInfo;
import dev.hieplp.telegram.bot.pitchtalk.common.model.Profile;
import dev.hieplp.telegram.bot.pitchtalk.common.model.Task;
import dev.hieplp.telegram.bot.pitchtalk.common.util.HeaderUtil;
import dev.hieplp.telegram.bot.pitchtalk.service.GameService;
import dev.hieplp.telegram.bot.pitchtalk.service.ProfileService;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.List;


@Slf4j
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class GameServiceImpl implements GameService {

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Static fields
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private static final String API_URL = "https://api.pitchtalk.app/v1/api";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Private fields
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private final Vertx vertx;

    private final ProfileService profileService;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Login
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public Future<Profile> login(String id) {
        log.info("Login: {}", id);

        // Check if profile is already logged in
        var profile = profileService.get(id);
        if (profile.isAccessTokenValid()) {
            log.debug("Profile already logged in: {}", profile.getId());
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {

            // Prepare payload
            var payload = new JsonObject()
                    .put("telegramId", profile.getTgId())
                    .put("username", profile.getUsername())
                    .put("hash", profile.getQueryId())
                    .put("photoUrl", "");

            // Prepare headers
            var headers = HeaderUtil.getHeaders(payload);

            // Prepare URL
            var url = API_URL + "/auth";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Login successfully: {}", buffer);
                        var data = buffer.toJsonObject();

                        profile.setAccessToken(data.getString("accessToken"));
                        profile.setAccessExpiredAt(System.currentTimeMillis() + Duration.ofHours(1).toMillis());

                        profileService.save(profile);

                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Login failed: {}", throwable.getMessage());

                        var res = new BaseResponse(throwable.getMessage());
                        if (StatusCode.UNAUTHORIZED.equals(res.getStatusCode())) {
                            log.error("Profile is unauthorized: {}", profile.getId());
                            profileService.delete(profile);
                        }

                        promise.fail(throwable);
                    });
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Farm
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void farm(String id) {
        log.info("Farm: {}", id);

        // Check if profile is already logged in
        var profile = Future.await(this.login(id));

        // Check if profile is farming already
        if (profile.cannotFarm()) {
            log.debug("Profile cannot farm: {}. Next: {}", profile.getId(), profile.getNextFarmAt());
            return;
        }

        // Get farm info
        var farmInfo = Future.await(this.getFarmInfo(profile));

        //
        if (farmInfo.isCompleted()) {
            log.debug("Farm is completed: {}", profile.getId());
            Future.await(claimFarming(profile));
        }

        if (!farmInfo.isActive()) {
            log.debug("Farm is started: {}", profile.getId());
            Future.await(startFarming(profile));
        }

        log.info("Farm successfully: {}", profile.getId());
    }

    private Future<FarmInfo> getFarmInfo(Profile profile) {
        log.info("Get farm info: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile);

            // Prepare URL
            var url = API_URL + "/farmings";

            // Send request
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.trace("Get farm info successfully: {}", buffer);
                        var data = buffer.toJsonObject();
                        var farmInfo = new FarmInfo(data);
                        promise.complete(farmInfo);
                    })
                    .onFailure(promise::fail);
        });
    }

    private Future<Void> startFarming(Profile profile) {
        log.info("Start farming: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = API_URL + "/users/create-farming";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Start farming successfully: {}", buffer);
                        profile.setNextFarmAt(System.currentTimeMillis() + Duration.ofHours(6).toMillis());
                        profileService.save(profile);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    private Future<Void> claimFarming(Profile profile) {
        log.info("Claim farming: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = API_URL + "/users/claim-farming";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Claim farming successfully: {}", buffer);
                        profile.setNextFarmAt(System.currentTimeMillis() + Duration.ofHours(6).toMillis());
                        profileService.save(profile);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Tasks
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void tasks(String id) {
        log.info("Tasks: {}", id);

        // Login
        var profile = Future.await(this.login(id));

        //
        var tasks = Future.await(this.getTasks(profile));

        //
        tasks.forEach(task -> {
            log.debug("Handle task: {} for profile: {}", task.getTitle(), profile.getId());

            if ("COMPLETED_CLAIMED".equals(task.getStatus())) {
                log.debug("Task is completed: {}", task.getTitle());
                return;
            }

            // Start task
            Future.await(this.startTask(profile, task));
            ThreadUtil.sleep(5);

            // Verify task
            Future.await(this.verifyTask(profile));
            ThreadUtil.sleep(5);
        });

        log.info("Tasks successfully: {}", profile.getId());
    }

    private Future<List<Task>> getTasks(Profile profile) {
        log.info("Get tasks: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile);

            // Prepare URL
            var url = API_URL + "/tasks";

            // Send request
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.trace("Get tasks successfully: {}", buffer);
                        var data = buffer.toJsonArray();
                        var tasks = data.stream()
                                .map(JsonObject.class::cast)
                                .map(Task::new)
                                .toList();
                        promise.complete(tasks);
                    })
                    .onFailure(promise::fail);
        });
    }

    private Future<Void> startTask(Profile profile, Task task) {
        log.info("Start task: {} for profile: {}", task.getTitle(), profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = API_URL + "/tasks/" + task.getId() + "/start";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Start task successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    private Future<Void> verifyTask(Profile profile) {
        log.info("Verify task for profile: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile);

            // Prepare URL
            var url = API_URL + "/tasks/verify";

            // Send request
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.trace("Verify task successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
}
