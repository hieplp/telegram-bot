package dev.hieplp.telegram.bot.midas.service.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.common.util.ThreadUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.midas.common.enums.TaskCategory;
import dev.hieplp.telegram.bot.midas.common.enums.TaskStatus;
import dev.hieplp.telegram.bot.midas.common.model.*;
import dev.hieplp.telegram.bot.midas.common.util.HeaderUtil;
import dev.hieplp.telegram.bot.midas.service.GameService;
import dev.hieplp.telegram.bot.midas.service.ProfileService;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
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
    private static final String API_URL = "https://api-tg-app.midas.app/api";

    //
    private static final Set<String> IGNORED_CATEGORIES = Set.of(
            TaskCategory.REFERRAL
    );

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

        return this.register(profile);
    }

    private Future<Profile> register(Profile profile) {
        log.info("Register: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();
            payload.put("initData", profile.getQueryId());
            payload.put("source", "ref_90e03b8f-15f7-4170-a3fa-7ba6ea71021c");

            // Prepare headers
            var headers = HeaderUtil.getHeaders(payload);

            // Prepare URL
            var url = API_URL + "/auth/register";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Register successfully: {}", buffer);

                        var accessToken = buffer.toString();
                        profile.setAccessToken(accessToken);
                        profile.setAccessExpiredAt(System.currentTimeMillis() + Duration.ofDays(1).toMillis());
                        profileService.save(profile);

                        promise.complete(profile);
                    })
                    .onFailure(promise::fail);
        });
    }

    private Future<UserInfo> getUserInfo(Profile profile) {
        log.info("Get user info: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile);

            // Prepare URL
            var url = API_URL + "/user";

            // Send request
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.trace("Get user info successfully: {}", buffer);
                        var userInfo = new UserInfo(buffer.toJsonObject());
                        promise.complete(userInfo);
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Checkin
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void checkin(String id) {
        log.info("Checkin: {}", id);

        // Login
        var profile = Future.await(this.login(id));

        // Get checkin info
        var checkinInfo = Future.await(this.getCheckinInfo(profile));

        // Check if profile can claim
        if (!checkinInfo.isClaimable()) {
            log.debug("Profile cannot claim: {}.", profile.getId());
            return;
        }

        // Claim checkin
        this.claimCheckin(profile)
                .onSuccess(v -> log.info("Checkin successfully: {}", profile.getId()))
                .onFailure(throwable -> log.error("Checkin failed: {}", profile.getId(), throwable));
    }

    private Future<CheckinInfo> getCheckinInfo(Profile profile) {
        log.info("Get checkin info: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile);

            // Prepare URL
            var url = API_URL + "/streak";

            // Send request
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get checkin info successfully: {}", buffer);
                        var checkinInfo = new CheckinInfo(buffer.toJsonObject());
                        promise.complete(checkinInfo);
                    })
                    .onFailure(promise::fail);
        });
    }

    private Future<Void> claimCheckin(Profile profile) {
        log.info("Claim checkin: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = API_URL + "/streak/claim";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Claim checkin successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Play games
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void playGames(String id) {
        log.info("Play games: {}", id);

        // Login
        var profile = Future.await(this.login(id));

        // Get user information
        var userInfo = Future.await(this.getUserInfo(profile));

        // Check if profile can play
        if (userInfo.getTickets() < 1) {
            log.debug("No ticket to play: {}", profile.getId());
            return;
        }

        for (var i = 1; i <= userInfo.getTickets(); i++) {
            log.debug("Play game: {}. Wait 3s.", i);
            ThreadUtil.sleep(3);
            Future.await(this.playGame(profile));
            log.debug("Game is played: {}. Wait 3s.", i);
            ThreadUtil.sleep(3);
        }

        log.info("All games are played successfully: {}", profile.getId());
    }

    private Future<Void> playGame(Profile profile) {
        log.info("Play game: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = API_URL + "/game/play";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Play game successfully: {}", buffer);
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

        // Get tasks
        var tasks = Future.await(this.getTasks(profile));

        //
        tasks.forEach(task -> {
            log.debug("Process task: {} for profile: {}", task.getName(), profile.getId());

            if (IGNORED_CATEGORIES.contains(task.getCategory())) {
                log.debug("Task category is ignored: {}", task.getName());
                return;
            }

            if (TaskStatus.COMPLETED.equals(task.getState())) {
                log.debug("Task is completed: {}. Ignore", task.getName());
                return;
            }

            if (TaskStatus.WAITING.equals(task.getState())) {
                Future.await(this.startTask(profile, task));
                log.debug("Task is started: {}. Wait 10s.", task.getName());
                ThreadUtil.sleep(10);
            }

            if (TaskStatus.CLAIMABLE.equals(task.getState())) {
                Future.await(this.claimTask(profile, task));
                log.debug("Task is claimed: {}. Wait 10s.", task.getName());
                ThreadUtil.sleep(10);
            }
        });

        log.info("All tasks are claimed successfully: {}", profile.getId());
    }

    private Future<List<Task>> getTasks(Profile profile) {
        log.info("Get tasks: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile);

            // Prepare URL
            var url = API_URL + "/tasks/available";

            // Send request
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get tasks successfully: {}", buffer);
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

    private Future<Task> startTask(Profile profile, Task task) {
        log.info("Start task: {} for profile: {}", task.getName(), profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = API_URL + "/tasks/start/" + task.getId();

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Start task successfully: {}", buffer);
                        var newTask = new Task(buffer.toJsonObject());
                        promise.complete(newTask);
                    })
                    .onFailure(promise::fail);
        });
    }

    private Future<Void> claimTask(Profile profile, Task task) {
        log.info("Claim task: {} for profile: {}", task.getName(), profile.getId());

        if (task.getCanBeClaimedAt() < System.currentTimeMillis()) {
            log.debug("Task is not claimable: {}. Ignore", task.getName());
            return Future.succeededFuture();
        }

        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = API_URL + "/tasks/claim/" + task.getId();

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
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
