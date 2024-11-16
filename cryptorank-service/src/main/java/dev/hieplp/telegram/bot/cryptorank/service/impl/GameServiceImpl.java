package dev.hieplp.telegram.bot.cryptorank.service.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.common.constants.StatusCode;
import dev.hieplp.telegram.bot.common.model.BaseResponse;
import dev.hieplp.telegram.bot.common.util.ThreadUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.cryptorank.common.model.Profile;
import dev.hieplp.telegram.bot.cryptorank.common.model.Task;
import dev.hieplp.telegram.bot.cryptorank.common.util.HeaderUtil;
import dev.hieplp.telegram.bot.cryptorank.common.util.RequestUtil;
import dev.hieplp.telegram.bot.cryptorank.common.util.TokenUtil;
import dev.hieplp.telegram.bot.cryptorank.service.GameService;
import dev.hieplp.telegram.bot.cryptorank.service.ProfileService;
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

    private static final String API_URL = "https://api.cryptorank.io/v0/tma";

    private static final String R_FARMING = "farming";
    private static final String R_STATE = "state";
    private static final String R_START = "START";
    private static final String R_TIMESTAMP = "timestamp";

    private static final Set<String> IGNORED_TASKS = Set.of(
            "connect",
            "milestone-referral-5",
            "join-chat",
            "milestone-points-10000",
            "milestone-points-25000"
    );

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
        var profile = profileService.get(id);
        return Future.future(promise -> {
            // Prepare JWT
            var jwt = TokenUtil.generateJwt(profile.getQueryId());
            profile.setAccessToken(jwt);

            profile.setProxy(null);

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile);

            // Prepare URL
            var url = API_URL + "/account";

            // Send request
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.trace("Login successfully: {}", buffer);

                        var data = RequestUtil.toData(buffer);

                        if (data.containsKey(R_FARMING)) {
                            // Ready to claim
                            var farming = data.getJsonObject(R_FARMING);

                            var farmingState = farming.getString(R_STATE);
                            profile.setActiveFarming(R_START.equals(farmingState));

                            var farmingStart = farming.getLong(R_TIMESTAMP);
                            profile.setNextClaimedAt(farmingStart + Duration.ofHours(6).toMillis());
                        } else {
                            // Not started yet
                            profile.setNextClaimedAt(0L);
                        }

                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Login failed: {}", throwable.getMessage());

                        var res = new BaseResponse(throwable.getMessage());
                        if (StatusCode.INTERNAL_SERVER_ERROR.equals(res.getStatusCode())) {
                            log.warn("Remove profile: {} due to unauthorized", profile.getId());
                            profileService.delete(profile.getId());
                        }

                        promise.fail(throwable);
                    });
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

        // Claim farming
        if (profile.isActiveFarming()) {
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
            var url = API_URL + "/account/end-farming";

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
            var url = API_URL + "/account/start-farming";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Start farming successfully: {}", buffer);

                        profile.setActiveFarming(true);
                        profile.setNextClaimedAt(System.currentTimeMillis() + Duration.ofHours(6).toMillis());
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
            if (task.isDone()) {
                log.debug("Task is done: {} for profile: {}", task.getName(), profile.getId());
                return;
            }

            // Check if task is ignored
            if (IGNORED_TASKS.contains(task.getType())) {
                log.debug("Task is ignored: {} for profile: {}", task.getName(), profile.getId());
                return;
            }

            log.debug("Handle task: {} for profile: {}", task.getName(), profile.getId());
            Future.await(this.claimTask(profile, task));
            log.debug("Handle task successfully: {} for profile: {}", task.getName(), profile.getId());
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
            var url = API_URL + "/account/tasks";

            // Send request
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.trace("Get tasks successfully: {}", buffer);

                        var data = RequestUtil.toArray(buffer);
                        var tasks = data.stream()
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
            var url = API_URL + "/account/claim/task/" + task.getId();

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
