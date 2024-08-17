package dev.hieplp.telegram.bot.tothemoon.service.impl;

import dev.hieplp.telegram.bot.common.util.TelegramUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.tothemoon.config.Planet;
import dev.hieplp.telegram.bot.tothemoon.config.Profile;
import dev.hieplp.telegram.bot.tothemoon.config.Task;
import dev.hieplp.telegram.bot.tothemoon.service.ToTheMoonService;
import dev.hieplp.telegram.bot.tothemoon.util.ToTheMoonUtil;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import static dev.hieplp.telegram.bot.tothemoon.verticle.ToTheMoonVerticle.PROFILES;

@Slf4j
@RequiredArgsConstructor
public class ToTheMoonServiceImpl implements ToTheMoonService {

    private static final String HOST = "https://moon.popp.club";

    private static final String R_INIT_DATA = "initData";
    private static final String R_INIT_DATA_UN_SAFE = "initDataUnSafe";
    private static final String R_ID = "id";
    private static final String R_TOKEN = "token";
    private static final String R_SIGN_IN = "signIn";
    private static final String R_ASSET = "asset";
    private static final String R_PROBE = "probe";
    private static final String R_TASK_ID = "taskId";
    private static final String R_NAME = "name";
    private static final String R_STATUS = "status";
    private static final String R_CODE = "code";

    private final Vertx vertx;

    @Override
    public void register(List<Profile> profiles) {
        log.info("Register profiles: {}", profiles);
        profiles.forEach(profile -> {
            var initDataUnSafe = TelegramUtil.parseQueryIdIntoJs(profile.getQueryId());
            profile.setInitDataUnSafe(initDataUnSafe);
            this.save(profile);
        });
        log.debug("Registered profiles: {}", PROFILES);
    }

    @Override
    public Future<Profile> login(String id) {
        log.info("Login with id: {}", id);

        var profile = PROFILES.get(id);

        if (profile.isAccessTokenValid()) {
            log.debug("Profile access token is still valid: {}", profile);
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            payload.put(R_INIT_DATA, profile.getQueryId());
            payload.put(R_INIT_DATA_UN_SAFE, profile.getInitDataUnSafe());

            //
            var headers = ToTheMoonUtil.getHeaders(payload);

            //
            WebUtil.post(vertx, HOST + "/pass/login", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.info("Login success: {}", buffer);

                        //
                        var data = ToTheMoonUtil.toData(buffer);

                        //
                        var token = data.getString(R_TOKEN, "");
                        var expiredAt = System.currentTimeMillis() + Duration.ofHours(12).toMillis();
                        profile.setAccessToken(token);
                        profile.setAccessExpiredAt(expiredAt);

                        //
                        var signIn = data.getInteger(R_SIGN_IN, 0);
                        profile.setSignIn(signIn);

                        //
                        var assets = data.getJsonObject(R_ASSET);
                        var probe = assets.getInteger(R_PROBE, 0);
                        profile.setProbe(probe);

                        //
                        this.save(profile);

                        //
                        promise.complete(profile);
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void checkin(String id) {
        log.info("Checkin with id: {}", id);

        var profile = Future.await(this.login(id));

        if (profile.getSignIn() == 1) {
            log.warn("Already checked in: {}", profile);
            return;
        }

        this.claimCheckin(profile)
                .onSuccess(v -> log.info("Checkin successfully: {}", profile))
                .onFailure(throwable -> log.error("Checkin failed: {}", profile, throwable));
    }

    @Override
    public Future<Void> claimCheckin(Profile profile) {
        log.info("Claim checkin for profile: {}", profile);
        return Future.future(promise -> {
            var payload = new JsonObject();
            var headers = ToTheMoonUtil.getHeaders(profile, payload);
            WebUtil.post(vertx, HOST + "/moon/sign/in", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Claim checkin successfully: {}", buffer);
                        profile.setSignIn(1);
                        this.save(profile);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void claimFarm(String id) {
        log.info("Claim farm with id: {}", id);

        // Get profile
        final var profile = Future.await(this.login(id));

        // Check can claim farm
        if (profile.canNotClaim()) {
            log.warn("Can not claim farm: {}", profile);
            return;
        }

        // Claim farm
        Future.await(claimFarm(profile)
                .onSuccess(res -> log.info("Claim farm successfully"))
                .onFailure(err -> log.error("Claim farm failed: ", err)));

        // Start farm
        this.startFarm(profile)
                .onSuccess(res -> log.info("Start farm successfully"))
                .onFailure(err -> log.error("Start farm failed: ", err));
    }

    @Override
    public Future<Void> startFarm(Profile profile) {
        log.info("Start farm for profile: {}", profile);
        return Future.future(promise -> {
            var headers = ToTheMoonUtil.getHeaders(profile);
            WebUtil.get(vertx, HOST + "/moon/farming", profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Start farm successfully: {}", buffer);
                        profile.setNextClaimedAt(System.currentTimeMillis() + Duration.ofMinutes(5).toMillis());
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> claimFarm(Profile profile) {
        log.info("Claim farm for profile: {}", profile);
        return Future.future(promise -> {
            var headers = ToTheMoonUtil.getHeaders(profile);
            WebUtil.get(vertx, HOST + "/moon/claim/farming", profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Claim farm successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void explore(String id) {
        log.info("Explore with id: {}", id);

        final var profile = Future.await(this.login(id));

        if (profile.getProbe() == 0) {
            log.warn("No probe to explore: {}", profile);
            return;
        }

        //
        var planets = Future.await(this.getPlanets(profile));

        //
        if (planets.isEmpty()) {
            log.warn("No planet to explore: {}", profile);
            return;
        }

        //
        planets.forEach(planet -> {
            Future.await(this.claimPlanet(profile, planet)
                    .onSuccess(v -> log.info("Claim planet successfully: {}", planet))
                    .onFailure(throwable -> log.error("Claim planet failed: {}", planet, throwable)));
        });

    }

    @Override
    public Future<List<Planet>> getPlanets(Profile profile) {
        log.info("Get planets for profile: {}", profile);
        return Future.future(promise -> {
            var headers = ToTheMoonUtil.getHeaders(profile);
            WebUtil.get(vertx, HOST + "/moon/planets", profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get planets successfully: {}", buffer);
                        var list = new ArrayList<Planet>();
                        var data = ToTheMoonUtil.toDataArray(buffer);
                        for (var datum : data) {
                            var js = (JsonObject) datum;

                            if (!js.containsKey(R_ID)) {
                                continue;
                            }

                            var id = js.getLong(R_ID);
                            list.add(Planet.builder()
                                    .id(id)
                                    .build());
                        }
                        promise.complete(list);
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> claimPlanet(Profile profile, Planet planet) {
        log.info("Claim planet: {} for profile: {}", planet, profile);
        return Future.future(promise -> {
            var headers = ToTheMoonUtil.getHeaders(profile);
            WebUtil.get(vertx, HOST + "/moon/explorer?plantId=" + planet.getId(), profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Claim planet successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void claimTasks(String id) {
        log.info("Claim tasks with id: {}", id);
        final var profile = Future.await(this.login(id));

        //
        Future.await(this.visitTaskSS(profile));

        //
        final var tasks = Future.await(this.getTasks(profile));

        tasks.forEach(task -> {
            Future.await(this.checkTask(profile, task)
                    .onSuccess(progress -> {
                        if (progress == 2) {
                            log.warn("Task already completed: {}", task);
                            return;
                        }

                        this.claimTask(profile, task)
                                .onSuccess(v -> log.info("Claim task successfully: {}", task))
                                .onFailure(throwable -> log.error("Claim task failed: {}", task, throwable));
                    })
                    .onFailure(throwable -> log.error("Claim task failed: {}", task, throwable)));
        });
    }

    @Override
    public Future<Void> visitTaskSS(Profile profile) {
        log.info("Visit task SS for profile: {}", profile);
        return Future.future(promise -> {
            var headers = ToTheMoonUtil.getHeaders(profile);
            WebUtil.get(vertx, HOST + "/moon/task/visit/ss", profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Visit task SS successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<List<Task>> getTasks(Profile profile) {
        log.info("Get tasks for profile: {}", profile);
        return Future.future(promise -> {
            var headers = ToTheMoonUtil.getHeaders(profile);
            WebUtil.get(vertx, HOST + "/moon/task/list", profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get tasks successfully: {}", buffer);
                        var list = new ArrayList<Task>();
                        var data = ToTheMoonUtil.toDataArray(buffer);
                        for (var datum : data) {
                            var js = (JsonObject) datum;

                            var taskId = js.getLong(R_TASK_ID, 0L);
                            var name = js.getString(R_NAME, "");
                            var status = js.getInteger(R_STATUS, 0);

                            list.add(Task.builder()
                                    .taskId(taskId)
                                    .name(name)
                                    .status(status)
                                    .build());
                        }
                        promise.complete(list);
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Integer> checkTask(Profile profile, Task task) {
        log.info("Check task: {} for profile: {}", task, profile);
        return Future.future(promise -> {
            var headers = ToTheMoonUtil.getHeaders(profile);
            var url = HOST + "/moon/task/check?taskId=" + task.getTaskId();
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Check task successfully: {}", buffer);
                        var data = ToTheMoonUtil.toDataInt(buffer);
                        promise.complete(data);
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> claimTask(Profile profile, Task task) {
        log.info("Claim task: {} for profile: {}", task, profile);
        return Future.future(promise -> {
            var headers = ToTheMoonUtil.getHeaders(profile);
            var url = HOST + "/moon/task/claim?taskId=" + task.getTaskId();
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Claim task successfully: {}", buffer);

                        var data = new JsonObject(buffer);
                        var code = data.getString(R_CODE, "");

                        if ("400".equals(code)) {
                            log.warn("Task: {} is not completed yet", task.getName());
                            promise.fail("Task is not completed yet");
                            return;
                        }

                        log.info("Task: {} is completed", task.getName());
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private void save(Profile profile) {
        PROFILES.put(profile.getId(), profile);
        log.debug("Saved profile: {}", profile);
    }

}
