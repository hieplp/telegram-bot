package dev.hieplp.telegram.bot.leapapp.service.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.common.constants.StatusCode;
import dev.hieplp.telegram.bot.common.model.BaseResponse;
import dev.hieplp.telegram.bot.common.util.RandomUtil;
import dev.hieplp.telegram.bot.common.util.ThreadUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.leapapp.common.model.*;
import dev.hieplp.telegram.bot.leapapp.common.util.HeaderUtil;
import dev.hieplp.telegram.bot.leapapp.service.GameService;
import dev.hieplp.telegram.bot.leapapp.service.ProfileService;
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

    private static final String API_URL = "https://api.leapapp.fun/api/v1";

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

        // Check if profile is already logged in
        var profile = profileService.get(id);
        if (profile.isAccessTokenValid()) {
            log.debug("Profile already logged in: {}", profile.getId());
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {

            // Prepare payload
            var payload = new JsonObject()
                    .put("initData", profile.getQueryId())
                    .put("referral_code", "4279990445");

            // Prepare headers
            var headers = HeaderUtil.getHeaders(payload);

            // Prepare URL
            var url = API_URL + "/auth/";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Login successfully: {}", buffer);
                        var data = buffer.toJsonObject();

                        profile.setAccessToken(data.getString("access_token"));
                        profile.setAccessExpiredAt(System.currentTimeMillis() + Duration.ofMinutes(30).toMillis());

                        profileService.save(profile);

                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Login failed: {}", throwable.getMessage());

                        var res = new BaseResponse(throwable.getMessage());
                        if (StatusCode.BAD_REQUEST.equals(res.getStatusCode())) {
                            log.error("Profile is unauthorized: {}", profile.getId());
                            profileService.delete(profile);
                        }

                        promise.fail(throwable);
                    });
        });
    }

    public Future<UserInfo> getUserInfo(Profile profile) {
        log.info("Get user info: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile);

            // Prepare URL
            var url = API_URL + "/user/";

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
    // ~~ Check in
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void checkIn(String id) {
        log.info("Check in: {}", id);

        // Login
        var profile = Future.await(this.login(id));

        // Check if profile can check in
        if (profile.cannotCheckIn()) {
            log.debug("Profile cannot check in: {}. Next: {}", profile.getId(), profile.getNextCheckInAt());
            return;
        }

        // Get daily reward
        var dailyReward = Future.await(this.getDailyReward(profile));

        // Claim daily reward
        profile.setNextCheckInAt(Duration.ofSeconds(dailyReward.getNextClaimAt()).toMillis());
        profileService.save(profile);

        // Check if profile can check in after getting daily reward
        if (profile.cannotCheckIn()) {
            log.debug("Profile still cannot check in: {}. Next: {}", profile.getId(), profile.getNextCheckInAt());
            return;
        }

        // Claim daily reward
        Future.await(this.claimDailyReward(profile));
    }

    public Future<DailyReward> getDailyReward(Profile profile) {
        log.info("Get daily reward: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile);

            // Prepare URL
            var url = API_URL + "/game/daily-reward/";

            // Send request
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.trace("Get daily reward successfully: {}", buffer);
                        var dailyReward = new DailyReward(buffer.toJsonObject());
                        promise.complete(dailyReward);
                    })
                    .onFailure(promise::fail);
        });
    }

    public Future<Void> claimDailyReward(Profile profile) {
        log.info("Claim daily reward: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = API_URL + "/game/daily-reward/";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Claim daily reward successfully: {}", buffer);
                        profile.setNextCheckInAt(System.currentTimeMillis() + Duration.ofHours(12).toMillis());
                        profileService.save(profile);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Hourly reward
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void claimHourlyReward(String id) {
        log.info("Claim hourly reward: {}", id);

        // Login
        var profile = Future.await(this.login(id));

        // Check if profile can claim hourly reward
        if (profile.cannotClaimHourlyReward()) {
            log.debug("Profile cannot claim hourly reward: {}. Next: {}", profile.getId(), profile.getNextHourlyRewardAt());
            return;
        }

        // Get hourly reward
        var hourlyReward = Future.await(this.getHourlyReward(profile));

        // Claim hourly reward
        profile.setNextHourlyRewardAt(Duration.ofSeconds(hourlyReward.getNextClaimAt()).toMillis());
        profileService.save(profile);

        // Check if profile can claim hourly reward after getting hourly reward
        if (profile.cannotClaimHourlyReward() || !hourlyReward.isCanClaim()) {
            log.debug("Profile still cannot claim hourly reward: {}. Next: {}", profile.getId(), profile.getNextHourlyRewardAt());
            return;
        }

        // Claim hourly reward
        Future.await(this.claimHourlyReward(profile));
    }

    public Future<HourlyReward> getHourlyReward(Profile profile) {
        log.info("Get hourly reward: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile);

            // Prepare URL
            var url = API_URL + "/game/hours-reward/";

            // Send request
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.trace("Get hourly reward successfully: {}", buffer);
                        var hourlyReward = new HourlyReward(buffer.toJsonObject());
                        promise.complete(hourlyReward);
                    })
                    .onFailure(promise::fail);
        });
    }

    public Future<Void> claimHourlyReward(Profile profile) {
        log.info("Claim hourly reward: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = API_URL + "/game/hours-reward/";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Claim hourly reward successfully: {}", buffer);
                        profile.setNextHourlyRewardAt(System.currentTimeMillis() + Duration.ofHours(1).toMillis());
                        profileService.save(profile);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Games
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void playGames(String id) {
        log.info("Play games: {}", id);

        // Login
        var profile = Future.await(this.login(id));

        // Get user info
        var userInfo = Future.await(this.getUserInfo(profile));

        //
        var playGameConfig = config.getPlayGameConfig();

        // Calculate game tickets
        var gameTickets = Math.min(userInfo.getGameTicket(), playGameConfig.getMaxGameTickets());

        // Play games
        for (var i = 0; i < gameTickets; i++) {
            log.debug("Play game: {} for profile: {}", i, profile.getId());
            Future.await(this.startGame(profile));
            ThreadUtil.sleep(RandomUtil.randomInt(playGameConfig.getMinPlayTime(), playGameConfig.getMaxPlayTime()));
            Future.await(this.endGame(profile));
        }

        log.info("Play {} games successfully: {}", gameTickets, profile.getId());
    }

    private Future<Void> startGame(Profile profile) {
        log.info("Start game: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = API_URL + "/game/start-game/";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Start game successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    private Future<Void> endGame(Profile profile) {
        log.info("End game: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var playGameConfig = config.getPlayGameConfig();
            var point = RandomUtil.randomInt(playGameConfig.getMinGamePoints(), playGameConfig.getMaxGamePoints());
            var payload = new JsonObject()
                    .put("points", point)
                    .put("record", point);

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = API_URL + "/game/end-game/";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("End game successfully: {}", buffer);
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
        var tasks = Future.await(this.getLeapTasks(profile));

        //
        tasks.forEach(task -> {
            log.debug("Handle task: {} for profile: {}", task.getName(), profile.getId());

            if (!"completed".equals(task.getStatus())) {
                log.debug("Task is not completed: {}", task.getName());
                return;
            }

            Future.await(this.claimTask(profile, task));
            ThreadUtil.sleep(5);
        });

        log.info("Tasks successfully: {}", profile.getId());
    }

    private Future<List<Task>> getLeapTasks(Profile profile) {
        log.info("Get leap tasks: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile);

            // Prepare URL
            var url = API_URL + "/quests?category=leap";

            // Send request
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.trace("Get leap tasks successfully: {}", buffer);
                        var data = buffer.toJsonObject();
                        var array = data.getJsonArray("array");
                        var tasks = array.stream()
                                .map(JsonObject.class::cast)
                                .map(Task::new)
                                .toList();
                        promise.complete(tasks);
                    })
                    .onFailure(promise::fail);
        });
    }

    private Future<Void> claimTask(Profile profile, Task task) {
        log.info("Claim task: {} for profile: {}", task.getName(), profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = API_URL + "/quests/" + task.getId() + "/";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Claim task successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
}
