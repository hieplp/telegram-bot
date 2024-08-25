package dev.hieplp.telegram.bot.tondrips.service.impl;

import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.tondrips.config.Profile;
import dev.hieplp.telegram.bot.tondrips.config.Task;
import dev.hieplp.telegram.bot.tondrips.service.TondripsService;
import dev.hieplp.telegram.bot.tondrips.util.TondripsUtil;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.List;

import static dev.hieplp.telegram.bot.tondrips.verticle.TondripsVerticle.PROFILES;

@Slf4j
@RequiredArgsConstructor
public class TondripsServiceImpl implements TondripsService {

    private static final String HOST = "https://api.tondrips.com/user";

    private static final String R_TASK = "task";
    private static final String R_USER_ID = "user_id";

    private final Vertx vertx;

    @Override
    public void register(List<Profile> profiles) {
        log.info("Register profiles: {}", profiles);
        profiles.forEach(profile -> {
            profile.setNextClaimAt(System.currentTimeMillis() + Duration.ofMinutes(5).toMillis());
            PROFILES.put(profile.getId(), profile);
            log.debug("Registered profile: {}", profile);
        });
        log.debug("Registered profiles: {}", PROFILES);
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void claim(String id) {
        log.info("Claim reward with id: {}", id);

        var profile = this.getProfile(id);

        if (profile.canNotClaim()) {
            log.warn("Can not claim reward: {} and nextClaimAt: {}", profile.getId(), profile.getNextClaimAt());
            return;
        }

        //
        var headers = TondripsUtil.getHeaders(profile);

        //
        var url = HOST + "/claim/" + profile.getQueryId();
        WebUtil.get(vertx, url, profile, headers)
                .onSuccess(buffer -> {
                    log.debug("Claim reward successfully: {}", buffer);
                    profile.setNextClaimAt(System.currentTimeMillis() + Duration.ofMinutes(5).toMillis());
                    this.save(profile);
                })
                .onFailure(err -> {
                    log.error("Unknown error when claim reward", err);
                });
    }

    @Override
    public void claimTasks(String id) {
        log.info("Claim tasks with id: {}", id);

        //
        var profile = this.getProfile(id);

        //
        var tasks = Future.await(this.getTasks(profile));

        //
        for (var task : tasks) {
            Future.await(this.claimTask(profile, task)
                    .onSuccess(v -> log.info("Claim task successfully: {}", task))
                    .onFailure(err -> log.error("Claim task failed: {}", task, err)));
        }
    }

    @Override
    public Future<List<Task>> getTasks(Profile profile) {
        return Future.future(promise -> {
            var headers = TondripsUtil.getHeaders(profile);
            var url = HOST + "/" + profile.getQueryId();
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get tasks successfully: {}", buffer);
                        var data = TondripsUtil.toData(buffer);

                        var tasks = data.getJsonArray("tasks")
                                .stream()
                                .map(JsonObject.class::cast)
                                .map(Task::new)
                                .toList();

                        promise.complete(tasks);

                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> claimTask(Profile profile, Task task) {
        log.info("Claim task for profile: {} and task: {}", profile.getId(), task.getName());
        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            payload.put(R_TASK, task.getTaskId());
            payload.put(R_USER_ID, profile.getQueryId());

            //
            var headers = TondripsUtil.getHeaders(profile, payload);

            //
            WebUtil.post(vertx, HOST + "/task", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Claim task successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private Profile getProfile(String id) {
        return PROFILES.get(id);
    }

    private void save(Profile profile) {
        PROFILES.put(profile.getId(), profile);
        log.debug("Saved profile: {}", profile);
    }

}
