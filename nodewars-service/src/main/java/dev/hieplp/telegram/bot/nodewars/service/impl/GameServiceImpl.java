package dev.hieplp.telegram.bot.nodewars.service.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.common.constants.StatusCode;
import dev.hieplp.telegram.bot.common.model.BaseProfile;
import dev.hieplp.telegram.bot.common.model.BaseResponse;
import dev.hieplp.telegram.bot.common.util.RandomUtil;
import dev.hieplp.telegram.bot.common.util.ThreadUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.nodewars.common.model.Config;
import dev.hieplp.telegram.bot.nodewars.common.model.Profile;
import dev.hieplp.telegram.bot.nodewars.common.model.Task;
import dev.hieplp.telegram.bot.nodewars.common.util.HeaderUtil;
import dev.hieplp.telegram.bot.nodewars.common.util.RequestUtil;
import dev.hieplp.telegram.bot.nodewars.service.GameService;
import dev.hieplp.telegram.bot.nodewars.service.ProfileService;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;


@Slf4j
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class GameServiceImpl implements GameService {

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Static fields
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    //
    private static final String API_URL = "https://nodewars.nodepay.ai";

    private static final String USER_API_URL = "https://user-domain.nodewars.codes/api/v1";
    private static final String GAME_API_URL = "https://game-domain.nodewars.codes/api/v1";
    private static final String GAME_V2_API_URL = "https://game-domain.nodewars.codes/api/v2";
    private static final String EARN_API_URL = "https://earn-domain.nodewars.codes/api/v1";

    //
    private static final String R_QUERY = "query";
    private static final String R_ACCESS = "access";
    private static final String R_REFRESH = "refresh";
    private static final String R_TOKEN = "token";
    private static final String R_FARMING = "farming";
    private static final String R_END_TIME = "endTime";
    private static final String R_PLAY_PASSES = "playPasses";
    private static final String R_TASKS = "tasks";
    private static final String R_GAME_ID = "gameId";
    private static final String R_POINTS = "points";

    //
    private static final String S_READY_FOR_CLAIM = "READY_FOR_CLAIM";
    private static final String S_NOT_STARTED = "NOT_STARTED";

    //
    private static final String T_SOCIAL_SUBSCRIPTION = "SOCIAL_SUBSCRIPTION";

    //

    private static final Set<String> NOT_IGNORED_TASKS = Set.of(
            T_SOCIAL_SUBSCRIPTION
    );

    private static final Set<String> IGNORED_TASK_STATUSES = Set.of(
            S_READY_FOR_CLAIM,
            S_NOT_STARTED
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

        var profile = profileService.get(id);

        if (profile.isAccessTokenValid()) {
            log.debug("Access token is valid: {}", profile.getId());
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();

            // Prepare headers
            var headers = HeaderUtil.getHeaders(payload);
            headers.add("Authorization", "Bearer " + profile.getQueryId());

            // Prepare URL
            var url = USER_API_URL + "/auth/provider/PROVIDER_TELEGRAM_MINI_APP";

            //
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Login successfully: {}", buffer);
                        var data = RequestUtil.toData(buffer);

                        var token = data.getJsonObject(R_TOKEN);
                        this.appendToken(profile, token);
                        profileService.save(profile);

                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Login failed: {}", throwable.getMessage());

                        //
                        var res = new BaseResponse(throwable.getMessage());
                        if (StatusCode.INTERNAL_SERVER_ERROR.equals(res.getStatusCode())) {
                            if (String.valueOf(res.getBody()).contains("InvalidArgument")) {
                                log.warn("Delete profile: {} due to invalid argument", profile.getId());
                                profileService.delete(profile.getId());
                            }
                        }

                        promise.fail(throwable);
                    });
        });
    }

    @Override
    public Future<Profile> getBalance(Profile profile) {
        log.info("Get balance: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile);

            // Prepare URL
            var url = GAME_API_URL + "/user/balance";

            // Send request
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.trace("Get balance successfully: {}", buffer);
                        var data = RequestUtil.toData(buffer);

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

                        // Update play passes
                        if (data.containsKey(R_PLAY_PASSES)) {
                            var playPasses = data.getInteger(R_PLAY_PASSES);
                            profile.setPlayPasses(playPasses);
                        }

                        // Update points
                        profileService.save(profile);

                        promise.complete(profile);
                    })
                    .onFailure(promise::fail);
        });
    }


    private Future<Profile> renewAccessToken(Profile profile) {
        log.info("Renew access token: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();
            payload.put(R_REFRESH, profile.getRefreshToken());

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = USER_API_URL + "/auth/refresh";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Renew access token successfully: {}", buffer);
                        var data = RequestUtil.toData(buffer);
                        this.appendToken(profile, data);
                        profileService.save(profile);
                        promise.complete(profile);
                    })
                    .onFailure(promise::fail);
        });
    }

    private Future<Profile> renewRefreshToken(Profile profile) {
        log.info("Renew refresh token: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();
            payload.put(R_QUERY, profile.getQueryId());

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = USER_API_URL + "/auth/provider/PROVIDER_TELEGRAM_MINI_APP";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Renew refresh token successfully: {}", buffer);
                        var data = RequestUtil.toData(buffer);

                        var token = data.getJsonObject(R_TOKEN);
                        this.appendToken(profile, token);
                        profileService.save(profile);

                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Renew refresh token failed: {}", throwable.getMessage());

                        //
                        var res = new BaseResponse(throwable.getMessage());
                        if (StatusCode.INTERNAL_SERVER_ERROR.equals(res.getStatusCode())) {
                            if (String.valueOf(res.getBody()).contains("InvalidArgument")) {
                                log.warn("Delete profile: {} due to invalid argument", profile.getId());
                                profileService.delete(profile.getId());
                            }
                        }

                        promise.fail(throwable);
                    });
        });
    }

    private void appendToken(Profile profile, JsonObject data) {
        final var accessToken = data.getString(R_ACCESS);
        profile.setAccessToken(accessToken);
        profile.setAccessExpiredAt(System.currentTimeMillis() + Duration.ofMinutes(50).toMillis());

        final var refreshToken = data.getString(R_REFRESH);
        profile.setRefreshToken(refreshToken);
        profile.setRefreshExpiredAt(System.currentTimeMillis() + Duration.ofHours(20).toMillis());
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Checkin
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void checkin(String id) {
        log.info("Checkin: {}", id);

        // Login
        var profile = Future.await(this.login(id));

//        // Check if profile can checkin
//        if (profile.canNotCheckin()) {
//            log.debug("Profile cannot checkin: {}. Next: {}", profile.getId(), profile.getNextCheckinAt());
//            return;
//        }
//
//        // Check if profile is already checked in
//        var status = Future.await(this.getCheckinStatus(profile));
//        if (!status) {
//            log.debug("Already checked in: {}", profile.getId());
//            return;
//        }
//
//        // Claim checkin
//        Future.await(this.claimCheckin(profile));
    }

    private Future<Boolean> getCheckinStatus(Profile profile) {
        log.info("Get checkin status: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile);

            // Prepare URL
            var url = GAME_API_URL + "/daily-reward?offset=-420";

            // Send request
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.trace("Checkin status successfully: {}", buffer);
                        promise.complete(true);
                    })
                    .onFailure(throwable -> {
                        log.error("Checkin status failed: {}", throwable.getMessage());

                        var res = new BaseResponse(throwable.getMessage());
                        if (StatusCode.NOT_FOUND.equals(res.getStatusCode())) {
                            profile.setNextCheckinAt(System.currentTimeMillis() + Duration.ofHours(6).toMillis());
                            profileService.save(profile);
                        }

                        promise.complete(false);
                    });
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
            var url = GAME_API_URL + "/daily-reward?offset=-420";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Claim checkin successfully: {}", buffer);
                        profile.setNextCheckinAt(System.currentTimeMillis() + Duration.ofHours(12).toMillis());
                        profileService.save(profile);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Farming
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void claim(String id) {
        log.info("Claim: {}", id);

        // Login
        var profile = Future.await(this.login(id));

        // Check if profile can claim
        if (profile.canNotClaim()) {
            log.debug("Profile cannot claim: {}. Next: {}", profile.getId(), profile.getNextClaimedAt());
            return;
        }

        // Get balance
        profile = Future.await(this.getBalance(profile));

        // Check if profile is already claimed
        if (profile.canNotClaim()) {
            log.debug("Already claimed: {}. Next: {}", profile.getId(), profile.getNextClaimedAt());
            return;
        }

        // Claim farming
        if (profile.farmingStarted()) {
            Future.await(this.claimFarming(profile));
        }

        // Start farming
        Future.await(this.startFarming(profile));
    }

    private Future<Void> claimFarming(Profile profile) {
        log.info("Claim farming: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = GAME_API_URL + "/farming/claim";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Claim farming successfully: {}", buffer);
                        promise.complete();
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
            var url = GAME_API_URL + "/farming/start";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Start farming successfully: {}", buffer);
                        var data = RequestUtil.toData(buffer);

                        //
                        var endTime = data.getLong(R_END_TIME);
                        profile.setNextClaimedAt(endTime);
                        profileService.save(profile);

                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Claim tasks
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void claimTasks(String id) {
        log.info("Claim tasks: {}", id);

        // Login
        var profile = Future.await(this.login(id));

        // Get tasks
        var tasks = Future.await(this.getTasks(profile));

        // Claim tasks
        tasks.forEach(task -> {
            // Check if task is done
            if (IGNORED_TASK_STATUSES.contains(task.getStatus())) {
                log.debug("Task is done: {} for profile: {}", task.getTitle(), profile.getId());
                return;
            }

            // Check if task is ignored
            if (!NOT_IGNORED_TASKS.contains(task.getId())) {
                log.debug("Task is ignored: {} for profile: {}", task.getTitle(), profile.getId());
                return;
            }

            // Check if task is already started
            if (S_NOT_STARTED.equals(task.getStatus())) {
                log.debug("Task is not started: {} for profile: {}", task.getTitle(), profile.getId());
                Future.await(this.startTask(profile, task));
            }

            // Claim task
            log.debug("Claim task: {} for profile: {}", task.getTitle(), profile.getId());
            Future.await(this.claimTask(profile, task));

            //
            log.debug("Task is claimed: {} for profile: {}. Wait 5s.", task.getTitle(), profile.getId());
            ThreadUtil.sleep(5);
        });

        log.info("All tasks are claimed successfully: {}", profile.getId());
    }

    private Future<List<Task>> getTasks(Profile profile) {
        log.info("Get tasks: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile);

            // Prepare URL
            var url = EARN_API_URL + "/tasks";

            // Send request
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.trace("Get tasks successfully: {}", buffer);

                        var data = RequestUtil.toArray(buffer);
                        var tasks = new ArrayList<Task>();
                        data
                                .stream()
                                .map(JsonObject.class::cast)
                                .forEach(parent -> {
                                    var tasksData = parent.getJsonArray(R_TASKS);
                                    var children = tasksData.stream()
                                            .map(JsonObject.class::cast)
                                            .map(Task::new)
                                            .toList();
                                    tasks.addAll(children);
                                });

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
            var url = EARN_API_URL + "/tasks/" + task.getId() + "/start";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Start task successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);

        });
    }

    private Future<Void> claimTask(Profile profile, Task task) {
        log.info("Claim task: {} for profile: {}", task.getTitle(), profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = EARN_API_URL + "/tasks/" + task.getId() + "/claim";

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
    // ~~ Play games
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void claimGames(String id) {
        log.info("Claim games: {}", id);

//        var gameConfig = config.getGameConfig();
//        var gameId = "gameId";
//
//        var points = RandomUtil.randomInt(gameConfig.getMinPoints(), gameConfig.getMaxPoints());
//        var data = Future.await(this.getGamePayload(profileService.get(id), gameId));
//        log.info("Data: {}", data);

        // Login
        var profile = Future.await(this.login(id));

        // Get balance
        profile = Future.await(this.getBalance(profile));

        //
        var gameConfig = config.getGameConfig();

        // Play all games
        var playPasses = Math.min(profile.getPlayPasses(), gameConfig.getMaxPlayPasses());
        log.debug("Play passes: {} for profile: {}", playPasses, profile.getId());

        //
        for (int i = 0; i < playPasses; i++) {
            log.debug("Play game: {} for profile: {}", i, profile.getId());
            var gameId = Future.await(this.playGame(profile));

            if (gameId.isBlank()) {
                log.debug("GameId is blank for profile: {}. Wait 30s and continue.", profile.getId());
                ThreadUtil.sleep(30);
                continue;
            }

            // Wait 30s
            log.debug("Game is played: {} for profile: {}. Wait 30s.", gameId, profile.getId());
            ThreadUtil.sleep(30);

            // Prepare payload
            var payload = Future.await(this.getGamePayload(profile, gameId));

            // Claim game
            Future.await(this.claimGame(profile, gameId, payload));

            // Wait 5s
            log.debug("Game is claimed: {} for profile: {}. Wait 10s.", gameId, profile.getId());
            ThreadUtil.sleep(10);
        }

        log.info("All games are played successfully: {}", profile.getId());
    }

    private Future<String> playGame(Profile profile) {
        log.info("Play game: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = GAME_V2_API_URL + "/game/play";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Play game successfully: {}", buffer);

                        if ("OK".equals(String.valueOf(buffer))) {
                            log.warn("Cannot get gameId for profile: {}", profile.getId());
                            promise.complete("");
                            return;
                        }

                        var data = RequestUtil.toData(buffer);
                        var gameId = data.getString(R_GAME_ID);
                        promise.complete(gameId);
                    })
                    .onFailure(promise::fail);
        });
    }

    private Future<Void> claimGame(Profile profile, String gameId, JsonObject payload) {
        log.info("Claim game: {} for profile: {}", gameId, profile.getId());
        return Future.future(promise -> {
            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = GAME_V2_API_URL + "/game/claim";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Claim game successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    private Future<JsonObject> getGamePayload(Profile profile, String gameId) {
        return Future.future(promise -> {
            log.info("Get game payload: {} for profile: {}", gameId, profile.getId());

            //
            var gameConfig = config.getGameConfig();

            //
            var blumAmount = RandomUtil.randomInt(gameConfig.getMinPoints(), gameConfig.getMaxPoints());
            var earnedPoints = new JsonObject();
            earnedPoints.put("BP", new JsonObject().put("amount", blumAmount));

            //
            var assetClicks = new JsonObject();
            assetClicks.put("BOMB", new JsonObject().put("clicks", 0));
            assetClicks.put("CLOVER", new JsonObject().put("clicks", blumAmount));
            assetClicks.put("FREEZE", new JsonObject().put("clicks", 0));

            // Prepare payload
            var payload = new JsonObject();
            payload.put("gameId", gameId);
            payload.put("earnedPoints", earnedPoints);
            payload.put("assetClicks", assetClicks);

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare url
            var url = gameConfig.getPayloadServer() + "/getPayload";

            // Send request
            WebUtil.post(vertx, url, new BaseProfile(), headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Get game payload successfully: {}", buffer);
                        promise.complete(new JsonObject(buffer));
                    })
                    .onFailure(promise::fail);
        });
    }
}
