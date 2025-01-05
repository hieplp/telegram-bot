package dev.hieplp.telegram.bot.uxuy.service.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.common.util.ThreadUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.uxuy.common.model.Config;
import dev.hieplp.telegram.bot.uxuy.common.model.FarmInfo;
import dev.hieplp.telegram.bot.uxuy.common.model.Profile;
import dev.hieplp.telegram.bot.uxuy.common.model.Task;
import dev.hieplp.telegram.bot.uxuy.common.util.HeaderUtil;
import dev.hieplp.telegram.bot.uxuy.common.util.RequestUtil;
import dev.hieplp.telegram.bot.uxuy.service.GameService;
import dev.hieplp.telegram.bot.uxuy.service.ProfileService;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.List;
import java.util.Set;


@Slf4j
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class GameServiceImpl implements GameService {

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Static fields
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    //
    private static final String API_URL = "https://miniapp.uxuy.one";
    private static final String RPC_API_URL = API_URL + "/rpc";

    // -
    private static final Set<String> IGNORED_TASKS = Set.of();

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Private fields
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private final Vertx vertx;

    private final Config config;

    private final ProfileService profileService;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Login
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public Future<Profile> login(String id) {
        log.info("Login: {}", id);

        // Get profile
        var profile = profileService.get(id);

        // Check if access token is valid
        if (profile.isAccessTokenValid()) {
            log.debug("Profile is valid: {}", profile.getId());
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            // Prepare form data
            var formData = profile.getQueryId();
            var payload = Buffer.buffer(formData);

            // Prepare headers
            var headers = HeaderUtil.getHeaders(payload);

            // Prepare URL
            var url = API_URL + "/jwt";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Login successfully: {}", buffer);

                        // Decode data
                        var data = buffer.toJsonObject();

                        // Access token
                        var accessToken = data.getString("jwtData");
                        profile.setAccessToken(accessToken);
                        profile.setAccessExpiredAt(System.currentTimeMillis() + Duration.ofDays(1).toMillis());

                        // Save profile
                        profileService.save(profile);

                        promise.complete(profile);
                    })
                    .onFailure((throwable -> {
                        log.error("Failed to login", throwable);

                        // Remove profile
                        profileService.delete(profile);
                        log.warn("Profile is removed: {}", profile.getId());

                        promise.fail(throwable);
                    }));
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Farming
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void claimFarming(String id) {
        log.info("Claim farming for profile: {}", id);

        // Login
        var profile = Future.await(this.login(id));

        // Check if farming is available
        if (profile.getNextFarming() > System.currentTimeMillis()) {
            log.debug("Farming is not available: {}. Next time: {}", profile.getId(), profile.getNextFarming());
            return;
        }

        // Get farming information
        var farmInfo = Future.await(this.getFarmInfo(profile));

        // Check if farming is finished
        var farmTime = farmInfo.getFarmTime() + farmInfo.getCoolDown();
        if (farmInfo.getSysTime() < farmTime) {
            log.debug("Farming is not finished: {}. Next time: {}", profile.getId(), farmTime);
            return;
        }

        // Claim farming
        var rewarded = farmInfo.isRewarded();
        if (farmInfo.isFinished() && !rewarded) {
            Future.await(this.claimFarming(profile, farmInfo));
            rewarded = true;

            log.debug("Farming is claimed: {}. Wait 10s.", profile.getId());
            ThreadUtil.sleep(10);
        }

        // Start farming
        if (rewarded) {
            Future.await(this.startFarming(profile, farmInfo));
            log.debug("Farming is started: {}", profile.getId());
        }

        // Update next farming time
        profile.setNextFarming(System.currentTimeMillis() + Duration.ofHours(3).toMillis());
        profileService.save(profile);

        log.info("Claim farming for profile: {} successfully", profile.getId());
    }


    private Future<FarmInfo> getFarmInfo(Profile profile) {
        log.info("Get farm info: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = RequestUtil.getPayload(
                    "wallet_getFarmInfo",
                    78611763
            );

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Send request
            WebUtil.post(vertx, RPC_API_URL, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Get farm info successfully: {}", buffer);
                        var farmInfo = new FarmInfo(buffer.toJsonObject());
                        promise.complete(farmInfo);
                    })
                    .onFailure(promise::fail);
        });
    }

    private Future<Void> claimFarming(Profile profile, FarmInfo farmInfo) {
        log.info("Claim farming: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = RequestUtil.getPayload(
                    "wallet_claimFarm",
                    542792293,
                    // group_id, farm_id, ""
                    farmInfo.getGroupId(),
                    farmInfo.getId(),
                    ""
            );

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Send request
            WebUtil.post(vertx, RPC_API_URL, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Claim farming successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    private Future<Void> startFarming(Profile profile, FarmInfo farmInfo) {
        log.info("Start farming: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = RequestUtil.getPayload(
                    "wallet_startFarm",
                    542792293,
                    // group_id, farm_id, ""
                    farmInfo.getGroupId(),
                    farmInfo.getId(),
                    ""
            );

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Send request
            WebUtil.post(vertx, RPC_API_URL, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Start farming successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Tasks
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void claimTasks(String id) {
        log.info("Claim tasks: {}", id);

        // Login
        var profile = Future.await(this.login(id));

        // Get all tasks
        var tasks = Future.await(this.getTasks(profile));

        // Process tasks
        tasks.forEach(task -> {
            // Ignore tasks
            if (IGNORED_TASKS.contains(task.getId())) {
                log.debug("Ignore task: {}", task.getId());
                return;
            }

            if (task.isRewarded()) {
                log.debug("Task is rewarded: {}", task.getId());
                return;
            }

            // Complete task
            var finished = task.isFinished();
            if (!task.isClicked()) {
                Future.await(this.completeTask(profile, task));
                log.debug("Task is completed: {}. Wait 10s.", task.getId());
                ThreadUtil.sleep(10);
                finished = true;
            }

            if (!finished) {
                log.debug("Task is not finished: {}", task.getId());
                return;
            }

            // Claim task
            Future.await(this.claimTask(profile, task));
            log.debug("Task is claimed: {}. Wait 10s.", task.getId());
            ThreadUtil.sleep(10);
        });

        log.info("Claim tasks: {} successfully", id);
    }

    private Future<List<Task>> getTasks(Profile profile) {
        log.info("Get tasks: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = RequestUtil.getPayload(
                    "wallet_adsList2",
                    649710614,
                    //
                    false
            );

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Send request
            WebUtil.post(vertx, RPC_API_URL, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Get tasks successfully: {}", buffer);
                        var data = buffer.toJsonObject();
                        var result = data.getJsonObject("result");
                        var items = result.getJsonArray("items");
                        var tasks = items.stream()
                                .map(JsonObject.class::cast)
                                .map(Task::new)
                                .toList();
                        promise.complete(tasks);
                    })
                    .onFailure(promise::fail);
        });
    }

    private Future<Void> completeTask(Profile profile, Task task) {
        log.info("Complete task: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = RequestUtil.getPayload(
                    "wallet_adsClick",
                    297490398,
                    // task_id
                    task.getId()
            );

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Send request
            WebUtil.post(vertx, RPC_API_URL, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Complete task successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    private Future<Void> claimTask(Profile profile, Task task) {
        log.info("Claim task: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = RequestUtil.getPayload(
                    "wallet_adsClaim",
                    432482742,
                    // task_id
                    task.getId(), ""
            );

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Send request
            WebUtil.post(vertx, RPC_API_URL, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Claim task successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
}
