package dev.hieplp.telegram.bot.major.service.impl;

import dev.hieplp.telegram.bot.common.util.RandomUtil;
import dev.hieplp.telegram.bot.common.util.ThreadUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.major.config.Profile;
import dev.hieplp.telegram.bot.major.config.Task;
import dev.hieplp.telegram.bot.major.service.MajorService;
import dev.hieplp.telegram.bot.major.util.MajorUtil;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import static dev.hieplp.telegram.bot.major.verticle.MajorVerticle.PROFILES;

@Slf4j
@RequiredArgsConstructor
public class MajorServiceImpl implements MajorService {

    private static final String HOST = "https://major.glados.app/api";

    private static final String R_INIT_DATA = "init_data";
    private static final String R_ID = "id";
    private static final String R_ACCESS_TOKEN = "access_token";
    private static final String R_TASK_ID = "task_id";
    private static final String R_TITLE = "title";
    private static final String R_COINS = "coins";

    private final Vertx vertx;

    @Override
    public void register(List<Profile> profiles) {
        log.info("Register profiles: {}", profiles);
        profiles.forEach(this::save);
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

            //
            var headers = MajorUtil.getHeaders(payload);

            //
            WebUtil.post(vertx, HOST + "/auth/tg/", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.info("Login success: {}", buffer);

                        //
                        var data = MajorUtil.toData(buffer);

                        //
                        var token = data.getString(R_ACCESS_TOKEN, "");
                        var expiredAt = System.currentTimeMillis() + Duration.ofHours(12).toMillis();
                        profile.setAccessToken(token);
                        profile.setAccessExpiredAt(expiredAt);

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

        if (profile.canNotCheckin()) {
            log.warn("Can not checkin: {}", profile);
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
            var headers = MajorUtil.getHeaders(profile, payload);
            WebUtil.post(vertx, HOST + "/user-visits/visit/", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Claim checkin successfully: {}", buffer);
                        profile.setNextCheckinAt(System.currentTimeMillis() + Duration.ofHours(24).toMillis());
                        this.save(profile);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void claimTasks(String id) {
        log.info("Claim tasks with id: {}", id);

        //
        final var profile = Future.await(this.login(id));

        //
        if (profile.canNotClaimTask()) {
            log.warn("Can not claim tasks: {} and nextTaskAt: {}", profile, profile.getNextTaskAt());
            return;
        }

        //
        final var trueTasks = Future.await(this.getTasks(profile, true));
        final var falseTasks = Future.await(this.getTasks(profile, false));

        var allTasks = new ArrayList<Task>();
        allTasks.addAll(trueTasks);
        allTasks.addAll(falseTasks);

        //
        allTasks.forEach(task -> {
            log.debug("Check task: {}", task.getTitle());
            Future.await(this.claimTask(profile, task)
                    .onSuccess(v -> log.info("Claim task successfully: {}", task))
                    .onFailure(throwable -> log.error("Claim task failed: {}", task, throwable)));
            ThreadUtil.sleep(Duration.ofSeconds(15).toMillis());
        });

        log.info("All tasks claimed successfully: {}", profile.getId());
        //
        profile.setNextTaskAt(System.currentTimeMillis() + Duration.ofDays(1).toMillis());
        this.save(profile);
    }

    @Override
    public Future<List<Task>> getTasks(Profile profile, boolean type) {
        log.info("Get tasks for profile: {} and type: {}", profile, type);
        return Future.future(promise -> {
            var headers = MajorUtil.getHeaders(profile);
            WebUtil.get(vertx, HOST + "/tasks/?is_daily=" + type, profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get tasks successfully: {}", buffer);
                        var data = MajorUtil.toDataArray(buffer);
                        var list = data.stream()
                                .map(datum -> (JsonObject) datum)
                                .map(js -> Task.builder()
                                        .taskId(js.getString(R_ID))
                                        .title(js.getString(R_TITLE))
                                        .build())
                                .toList();
                        promise.complete(list);
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> claimTask(Profile profile, Task task) {
        log.info("Claim task: {} for profile: {}", task, profile);
        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            payload.put(R_TASK_ID, task.getTaskId());
            //
            var headers = MajorUtil.getHeaders(profile, payload);
            //
            WebUtil.post(vertx, HOST + "/tasks/", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Claim task successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public void holdCoin(String id) {
        log.info("Hold coin with id: {}", id);

        //
        var profile = Future.await(this.login(id));

        //
        if (profile.canNotHoldCoin()) {
            log.warn("Can not hold coin: {} and nextHoldCoinAt: {}", profile, profile.getNextHoldCoinAt());
            return;
        }

        //
        var payload = new JsonObject();
        payload.put(R_COINS, RandomUtil.randomInt(850, 900));

        //
        var headers = MajorUtil.getHeaders(profile, payload);

        //
        WebUtil.post(vertx, HOST + "/bonuses/coins/", profile, headers, payload)
                .onSuccess(buffer -> {
                    log.info("Hold coin successfully: {}", buffer);
                    profile.setNextHoldCoinAt(System.currentTimeMillis() + Duration.ofHours(8).toMillis());
                    this.save(profile);
                })
                .onFailure(throwable -> log.error("Hold coin failed: ", throwable));
    }

    @Override
    public void spinRoulette(String id) {
        log.info("Spin roulette with id: {}", id);

        //
        var profile = Future.await(this.login(id));

        //
        if (profile.canNotSpinRoulette()) {
            log.warn("Can not spin roulette: {} and nextSpinRouletteAt: {}", profile, profile.getNextSpinRouletteAt());
            return;
        }

        //
        var payload = new JsonObject();

        //
        var headers = MajorUtil.getHeaders(profile, payload);

        //
        WebUtil.post(vertx, HOST + "/roulette", profile, headers, payload)
                .onSuccess(buffer -> {
                    log.info("Spin roulette successfully: {}", buffer);
                    profile.setNextSpinRouletteAt(System.currentTimeMillis() + Duration.ofHours(8).toMillis());
                    this.save(profile);
                })
                .onFailure(throwable -> log.error("Spin roulette failed: ", throwable));
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private void save(Profile profile) {
        PROFILES.put(profile.getId(), profile);
        log.debug("Saved profile: {}", profile);
    }

}
