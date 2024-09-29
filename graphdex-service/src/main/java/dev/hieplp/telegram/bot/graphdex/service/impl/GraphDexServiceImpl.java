package dev.hieplp.telegram.bot.graphdex.service.impl;

import dev.hieplp.telegram.bot.common.constants.StatusCode;
import dev.hieplp.telegram.bot.common.exception.NotFoundException;
import dev.hieplp.telegram.bot.common.model.BaseResponse;
import dev.hieplp.telegram.bot.common.service.ConfigService;
import dev.hieplp.telegram.bot.common.service.impl.ConfigServiceImpl;
import dev.hieplp.telegram.bot.common.util.ThreadUtil;
import dev.hieplp.telegram.bot.common.util.TimeUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.graphdex.config.Profile;
import dev.hieplp.telegram.bot.graphdex.config.Task;
import dev.hieplp.telegram.bot.graphdex.service.GraphDexService;
import dev.hieplp.telegram.bot.graphdex.util.GraphDexUtil;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.List;
import java.util.stream.Stream;

import static dev.hieplp.telegram.bot.graphdex.verticle.GraphDexVerticle.PROFILES;


@Slf4j
public class GraphDexServiceImpl implements GraphDexService {

    private static final String HOST = "https://back-bot.graphdex.app/api/v2";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private final Vertx vertx;

    private final ConfigService configService = new ConfigServiceImpl();

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public GraphDexServiceImpl(Vertx vertx) {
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
                    profile.setQueryId(baseProfile.getQueryId());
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
        return Future.future(promise -> {
            var headers = GraphDexUtil.getHeaders(profile);
            var url = HOST + "/auth/webapp/login";
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Login successfully: {}", buffer);
                        var data = GraphDexUtil.toData(buffer);

                        var graphDexId = data.getString("id");
                        profile.setGraphDexId(graphDexId);

                        this.save(profile);

                        promise.complete(profile);
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public void claimJob(String id) {
        log.info("Claim with profile: {}", id);

        //
        var profile = Future.await(this.login(id));

        if (profile.canNotClaim()) {
            log.warn("It's not time to claim for profile: {}. NextClaimedAt: {}", id, profile.getNextClaimedAt());
            return;
        }

        //
        profile = Future.await(this.getLatestJob(profile));

        //
        if (profile.canNotClaim()) {
            log.warn("It's still not time to claim for profile: {}. NextClaimedAt: {}", id, profile.getNextClaimedAt());
            return;
        }

        if ("READY".equalsIgnoreCase(profile.getClaimStatus())) {
            log.debug("Job already claimed for profile: {}", id);
            Future.await(this.claimJob(profile));
        }

        //
        this.startJob(profile)
                .onSuccess(v -> log.info("Start successfully for profile: {}", id))
                .onFailure(throwable -> log.error("Start failed for profile: {}", id, throwable));
    }

    @Override
    public Future<Profile> getLatestJob(Profile profile) {
        log.info("Get latest job with profile: {}", profile.getId());
        return Future.future(promise -> {
            var headers = GraphDexUtil.getHeaders(profile);
            var url = HOST + "/widget/users/" + profile.getGraphDexId() + "/projects/fd70c7ca-85b9-4d93-905b-957b4bde17c0/latest_job";
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get latest job successfully: {}", buffer);
                        var data = GraphDexUtil.toData(buffer);

                        var status = data.getString("status");
                        profile.setClaimStatus(status);

                        var endedAt = data.getString("end_period", null);
                        if (endedAt != null) {
                            profile.setNextClaimedAt(TimeUtil.toMillisFromLocalDate(endedAt));
                        }

                        this.save(profile);

                        promise.complete(profile);
                    })
                    .onFailure(err -> {
                        log.error("Get latest job failed: {}", err.getMessage());

                        // Job has not been started yet
                        var res = new BaseResponse(err.getMessage());
                        if (StatusCode.NOT_FOUND.equals(res.getStatusCode())) {
                            profile.setClaimStatus("NOT_FOUND");
                            profile.setNextClaimedAt(0L);
                            this.save(profile);
                            promise.complete(profile);
                            return;
                        }

                        promise.fail(err);
                    });
        });
    }

    @Override
    public Future<Void> claimJob(Profile profile) {
        log.info("Claim job with profile: {}", profile.getId());
        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            //
            var headers = GraphDexUtil.getHeaders(profile, payload);
            //
            var url = HOST + "/widget/users/" + profile.getGraphDexId() + "/jobs/54136c51-d165-4937-a349-640fb3d68f3f/complete";
            //
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Claim job successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> startJob(Profile profile) {
        log.info("Start job with profile: {}", profile.getId());
        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            //
            var headers = GraphDexUtil.getHeaders(profile, payload);
            //
            var url = HOST + "/widget/users/" + profile.getGraphDexId() + "/projects/fd70c7ca-85b9-4d93-905b-957b4bde17c0/jobs";
            //
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Start job successfully: {}", buffer);

                        profile.setClaimStatus("PROCESSING");
                        profile.setNextClaimedAt(System.currentTimeMillis() + Duration.ofHours(8).toMillis());
                        this.save(profile);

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
        var staticTasks = Future.await(this.getTasks(profile, "static_tasks"));
        var activeTasks = Future.await(this.getTasks(profile, "active_tasks"));
        var tasks = Stream.of(staticTasks, activeTasks)
                .flatMap(List::stream)
                .toList();

        //
        tasks.forEach(task -> {
            if (task.isCompleted()) {
                log.debug("Task: {} already completed", task.getName());
                return;
            }

            Future.await(this.claimTask(profile, task));
            ThreadUtil.sleep(5);
        });

        //
        log.info("Claimed all tasks for profile: {}", id);
    }

    @Override
    public Future<List<Task>> getTasks(Profile profile, String type) {
        log.info("Get tasks with profile: {} and type: {}", profile.getId(), type);
        return Future.future(promise -> {
            //
            var headers = GraphDexUtil.getHeaders(profile);
            //
            var url = HOST + "/widget/users/" + profile.getGraphDexId() + "/projects/fd70c7ca-85b9-4d93-905b-957b4bde17c0/" + type;
            //
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get tasks successfully: {}", buffer);
                        var data = GraphDexUtil.toData(buffer);
                        var results = data.getJsonArray("results");
                        var tasks = results.stream()
                                .map(JsonObject.class::cast)
                                .map(Task::new)
                                .toList();
                        promise.complete(tasks);
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> startTask(Profile profile, Task task) {
        log.info("Start task with profile: {} and task: {}", profile.getId(), task.getName());
        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            payload.put("access_token", profile.getAccessToken());
            payload.put("name", task.getName());
            payload.put("adId", null);
            //
            var headers = GraphDexUtil.getHeaders(profile, payload);
            //
            var url = HOST + "/socialtask/start?access_token=" + profile.getAccessToken();
            //
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Start task successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> claimTask(Profile profile, Task task) {
        log.info("Claim task with profile: {} and task: {}", profile.getId(), task.getName());
        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            //
            var headers = GraphDexUtil.getHeaders(profile, payload);
            //
            var url = HOST + "/widget/users/" + profile.getGraphDexId() + "/projects/fd70c7ca-85b9-4d93-905b-957b4bde17c0/tasks/" + task.getId() + "/completed";
            //
            WebUtil.post(vertx, url, profile, headers, payload)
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
