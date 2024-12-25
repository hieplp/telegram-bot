package dev.hieplp.telegram.bot.mq.service.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.common.constants.StatusCode;
import dev.hieplp.telegram.bot.common.util.RandomUtil;
import dev.hieplp.telegram.bot.common.util.ThreadUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.mq.common.model.*;
import dev.hieplp.telegram.bot.mq.common.util.HeaderUtil;
import dev.hieplp.telegram.bot.mq.common.util.RequestUtil;
import dev.hieplp.telegram.bot.mq.service.GameService;
import dev.hieplp.telegram.bot.mq.service.ProfileService;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;


@Slf4j
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class GameServiceImpl implements GameService {

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Static fields
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    //
    private static final String API_URL = "https://tgapp-api.matchain.io/api/tgapp/v1";

    //
    private static final String R_UID = "uid";
    private static final String R_FIRST_NAME = "first_name";
    private static final String R_LAST_NAME = "last_name";
    private static final String R_TG_LOGIN_PARAMS = "tg_login_params";
    private static final String R_NEXT_CLAIM_TIMESTAMP = "next_claim_timestamp";
    private static final String R_TOKEN = "token";
    private static final String R_GAME_ID = "game_id";
    private static final String R_GAME_COUNT = "game_count";
    private static final String R_POINT = "point";
    private static final String R_CODE = "code";
    private static final String R_TYPE = "type";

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
            log.debug("Access token is still valid: {}. Next: {}", profile.getId(), profile.getAccessExpiredAt());
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();
            payload.put(R_UID, profile.getTgId());
            payload.put(R_FIRST_NAME, profile.getTgFirstName());
            payload.put(R_LAST_NAME, profile.getTgLastName());
            payload.put(R_TG_LOGIN_PARAMS, profile.getQueryId());

            // Prepare headers
            var headers = HeaderUtil.getHeaders(payload);

            // Prepare URL
            var url = API_URL + "/user/login";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Login successfully: {}", buffer);

                        // Check if user is authorized
                        var raw = new JsonObject(buffer);
                        var status = raw.getInteger(R_CODE, 0);
                        if (StatusCode.UNAUTHORIZED.equals(status)) {
                            log.warn("Delete profile: {} due to unauthorized", profile.getId());
                            profileService.delete(profile.getId());
                            promise.fail("User is unauthorized");
                            return;
                        }

                        var data = RequestUtil.toData(buffer);

                        // Get access token
                        var accessToken = data.getString(R_TOKEN, "");
                        profile.setAccessToken(accessToken);
                        profile.setAccessExpiredAt(System.currentTimeMillis() + Duration.ofDays(3).toMillis());

                        // Update profile
                        profileService.save(profile);

                        promise.complete(profile);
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

        // Get farming
        var farming = Future.await(this.getFarming(profile));

        // Check if profile can claim
        if (farming.getNextClaimedAt() > System.currentTimeMillis()) {
            log.debug("Profile cannot claim: {}. Next: {}", profile.getId(), farming.getNextClaimedAt());
            profile.setNextClaimedAt(farming.getNextClaimedAt());
            profileService.save(profile);
            return;
        }

        // Claim reward
        Future.await(this.claimFarming(profile));

        // Start farming
        Future.await(this.startFarming(profile));

        // Claim booster
        Future.await(this.claimBooster(profile, "daily"));
    }

    private Future<FarmingInfo> getFarming(Profile profile) {
        log.info("Get farming: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = RequestUtil.getAuthReq(profile);

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = API_URL + "/point/reward";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Get farming successfully: {}", buffer);
                        var data = RequestUtil.toData(buffer);
                        var nextClaimedAt = data.getLong(R_NEXT_CLAIM_TIMESTAMP, 0L);
                        promise.complete(FarmingInfo.builder()
                                .nextClaimedAt(nextClaimedAt)
                                .build());
                    })
                    .onFailure(promise::fail);
        });
    }

    private Future<Void> claimFarming(Profile profile) {
        log.info("Claim farming: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = RequestUtil.getAuthReq(profile);

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = API_URL + "/point/reward/claim";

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
            var payload = RequestUtil.getAuthReq(profile);

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = API_URL + "/point/reward/farming";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Start farming successfully: {}", buffer);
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
            if (task.isComplete()) {
                log.debug("Task is done: {}. Ignore", task.getName());
                return;
            }

            //
            Future.await(this.startTask(profile, task));
            log.debug("Task is started: {}. Wait 3s.", task.getName());
            ThreadUtil.sleep(3);

            //
            Future.await(this.claimTask(profile, task));
            log.debug("Task is claimed: {}. Wait 3s.", task.getName());
            ThreadUtil.sleep(3);
        });

        log.info("All tasks are claimed successfully: {}", profile.getId());
    }

    private Future<List<Task>> getTasks(Profile profile) {
        log.info("Get tasks: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = RequestUtil.getAuthReq(profile);

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = API_URL + "/point/task/list";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Get tasks successfully: {}", buffer);

                        var data = RequestUtil.toData(buffer);

                        // MatChain
                        var matChainTasks = this.getTasks(data.getJsonArray("Matchain Ecosystem"));

                        // Tasks
                        var tasks = this.getTasks(data.getJsonArray("Tasks"));

                        // Merge
                        tasks.addAll(matChainTasks);

                        promise.complete(tasks);
                    })
                    .onFailure(promise::fail);
        });
    }

    private List<Task> getTasks(JsonArray jsonArray) {
        return jsonArray.stream()
                .map(JsonObject.class::cast)
                .map(Task::new)
                .collect(Collectors.toList());
    }

    private Future<Void> startTask(Profile profile, Task task) {
        log.info("Start task: {} for profile: {}", task.getName(), profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = RequestUtil.getAuthReq(profile);
            payload.put(R_TYPE, task.getName());

            // Prepare headers
            var headers = HeaderUtil.getHeaders(payload);

            // Prepare URL
            var url = API_URL + "/point/task/complete";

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
        log.info("Claim task: {} for profile: {}", task.getName(), profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = RequestUtil.getAuthReq(profile);
            payload.put(R_TYPE, task.getName());

            // Prepare headers
            var headers = HeaderUtil.getHeaders(payload);

            // Prepare URL
            var url = API_URL + "/point/task/claim";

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

        // Login
        var profile = Future.await(this.login(id));

        // Get game rule
        var gameRule = Future.await(this.getGameRule(profile));

        //  Check if game is available
        if (gameRule.getGameCount() == 0) {
            log.debug("No game to play: {}", profile.getId());
            return;
        }

        // Claim booster
        this.claimBooster(profile, "game");

        // Play games
        for (int i = 0; i < gameRule.getGameCount(); i++) {
            var game = Future.await(this.playGame(profile));
            if (StringUtils.isBlank(game.getGameId())) {
                log.debug("No game to play: {}", profile.getId());
                continue;
            }

            // Wait 30s
            log.debug("Game is played: {}. Wait 30s.", game.getGameId());
            ThreadUtil.sleep(30);

            // Claim game
            Future.await(this.claimGame(profile, game));
        }

        log.info("All games are played successfully: {}", profile.getId());
    }

    private Future<GameRule> getGameRule(Profile profile) {
        log.info("Get game rule: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = RequestUtil.getAuthReq(profile);

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = API_URL + "/game/rule";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Get game rule successfully: {}", buffer);
                        var data = RequestUtil.toData(buffer);
                        var gameRule = GameRule.builder()
                                .gameCount(data.getInteger(R_GAME_COUNT, 0))
                                .build();
                        promise.complete(gameRule);
                    })
                    .onFailure(promise::fail);
        });
    }

    private Future<Game> playGame(Profile profile) {
        log.info("Play game: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile);

            // Prepare URL
            var url = API_URL + "/game/play";

            // Send request
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.trace("Play game successfully: {}", buffer);
                        var data = RequestUtil.toData(buffer);
                        var game = Game.builder()
                                .gameId(data.getString(R_GAME_ID, ""))
                                .gameCount(data.getInteger(R_GAME_COUNT, 0))
                                .build();
                        promise.complete(game);
                    })
                    .onFailure(promise::fail);
        });
    }

    private Future<Void> claimGame(Profile profile, Game game) {
        log.info("Claim game: {} for profile: {}", game.getGameId(), profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = RequestUtil.getAuthReq(profile);
            payload.put(R_GAME_ID, game.getGameId());
            payload.put(R_POINT, RandomUtil.randomInt(config.getGameConfig().getMinPoints(), config.getGameConfig().getMaxPoints()));

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = API_URL + "/game/claim";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Claim game successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Claim booster
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public Future<Void> claimBooster(Profile profile, String type) {
        log.info("Claim booster: {} for profile: {}", type, profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = RequestUtil.getAuthReq(profile);
            payload.put(R_TYPE, type);

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = API_URL + "/daily/task/purchase";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Claim booster successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

}
