package dev.hieplp.telegram.bot.frogfarm.service.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.common.util.ThreadUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.frogfarm.common.model.*;
import dev.hieplp.telegram.bot.frogfarm.common.util.HeaderUtil;
import dev.hieplp.telegram.bot.frogfarm.common.util.RequestUtil;
import dev.hieplp.telegram.bot.frogfarm.service.GameService;
import dev.hieplp.telegram.bot.frogfarm.service.ProfileService;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Set;


@Slf4j
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class GameServiceImpl implements GameService {

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Static fields
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private static final String API_URL = "https://api.frogfarm.site/api";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Private fields
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private static final Set<String> IGNORED_TASKS = Set.of(
            "other",
            "by_bit_register",
            "by_bit_trade",
            "bing_x_register",
            "bing_x_trade",
            "invite_1",
            "invite_5",
            "invite_10",
            "invite_20",
            "invite_30",
            "invite_40",
            "invite_50"
    );
    private final Vertx vertx;
    private final Config config;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Login
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private final ProfileService profileService;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Claim reward
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public Future<Profile> login(String id) {
        log.info("Login: {}", id);
        var profile = profileService.get(id);
        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();
            payload
                    .put("user_id", profile.getTgId())
                    .put("username", profile.getTgUsername())
                    .put("first_name", profile.getTgFirstName())
                    .put("last_name", profile.getTgLastName())
                    .put("referral", profile.getTgReferral());

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = API_URL + "/user/" + profile.getTgId() + "/per/hour";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Login successfully: {}", buffer);
                        var data = RequestUtil.toData(buffer);

                        // Get reward info
                        var reward = new RewardInfo(data);
                        profile.setRewardInfo(reward);

                        // Get check in info
                        var checkIn = new CheckInInfo(data);
                        profile.setCheckInInfo(checkIn);

                        // Save profile
                        profileService.save(profile);

                        promise.complete(profile);
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public void claimReward(String id) {
        log.info("Claim reward: {}", id);

        // Login
        var profile = Future.await(this.login(id));

        // Check if profile can claim reward
        if (profile.cannotClaimReward()) {
            log.debug("Profile cannot claim reward: {}. Next: {}", profile.getId(), profile.getRewardInfo().getNextClaimAt());
            return;
        }

        // Claim reward
        Future.await(this.claimReward(profile));
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Check in
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public Future<Void> claimReward(Profile profile) {
        log.info("Claim reward for profile: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = API_URL + "/user/" + profile.getTgId() + "/claim";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Claim reward successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public void checkIn(String id) {
        log.info("Check in: {}", id);

        // Login
        var profile = Future.await(this.login(id));

        // Check if profile can check in
        if (profile.cannotCheckIn()) {
            log.debug("Profile cannot check in: {}. Next: {}", profile.getId(), profile.getCheckInInfo().getNextCheckInAt());
            return;
        }

        // Claim daily bonus
        Future.await(this.claimDailyBonus(profile));
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Tasks
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private Future<Void> claimDailyBonus(Profile profile) {
        log.info("Claim daily bonus: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = API_URL + "/user/" + profile.getTgId() + "/bonus";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Claim daily bonus successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public void tasks(String id) {
        log.info("Tasks: {}", id);

        // Login
        var profile = Future.await(this.login(id));

        //
        var tasks = Future.await(this.getTasks(profile));

        //
        tasks.forEach(task -> {
            if (IGNORED_TASKS.contains(task.getType())) {
                log.debug("Task is ignored: {} for profile: {}", task.getTitle(), profile.getId());
                return;
            }

            if (task.getInput() == 3) {
                log.debug("Task is completed: {} for profile: {}", task.getTitle(), profile.getId());
                return;
            }

            log.debug("Handle task: {} for profile: {}", task.getTitle(), profile.getId());
            Future.await(this.claimTask(profile, task));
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
                        log.trace("Get tasks: {}", buffer);
                        var array = RequestUtil.toArray(buffer);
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
        log.info("Claim task: {} for profile: {}", task.getTitle(), profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = API_URL + "/user/" + profile.getTgId() + "/task/" + task.getId();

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
