package dev.hieplp.telegram.bot.major.service.impl;

import dev.hieplp.telegram.bot.common.constants.StatusCode;
import dev.hieplp.telegram.bot.common.model.BaseResponse;
import dev.hieplp.telegram.bot.common.service.ConfigService;
import dev.hieplp.telegram.bot.common.service.impl.ConfigServiceImpl;
import dev.hieplp.telegram.bot.common.util.RandomUtil;
import dev.hieplp.telegram.bot.common.util.ThreadUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.major.config.Profile;
import dev.hieplp.telegram.bot.major.config.Task;
import dev.hieplp.telegram.bot.major.service.MajorService;
import dev.hieplp.telegram.bot.major.util.MajorUtil;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;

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
    private static final String R_TYPE = "type";
    private static final String R_IS_COMPLETED = "is_completed";
    private static final String R_COINS = "coins";

    private static Pair<String, String[]> DUROV = Pair.of("durov", new String[4]);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private final Vertx vertx;

    private final ConfigService configService = new ConfigServiceImpl();

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void register(String gameId) {
        log.info("Register game: {}", gameId);

        var config = Future.await(configService.getConfig(vertx, gameId));

        var configMap = Buffer.buffer(config.getConfig()).toJsonObject();

        // Durov
        var durovStr = configMap.getString("puzzleDurov");
        var durovVal = durovStr.split("\\|");
        DUROV = Pair.of(durovVal[0], durovVal[1].split(","));

        //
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
                    .onFailure(err -> {
                        log.error("Login failed: ", err);

                        var res = new BaseResponse(err.getMessage());
                        if (StatusCode.UNAUTHORIZED.equals(res.getStatusCode())) {
                            log.warn("Remove profile: {} because of unauthorized", profile.getId());
                            PROFILES.remove(profile.getId());
                        }

                        promise.fail(err);
                    });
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
        var ignoredMap = List.of("code", "boost", "ton_transaction", "donate", "referral");

        //
        allTasks
                .stream()
                .filter(task -> !ignoredMap.contains(task.getType()))
                .filter(task -> !task.getStatus())
                .forEach(task -> {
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
                                        .type(js.getString(R_TYPE))
                                        .status(js.getBoolean(R_IS_COMPLETED))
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
        WebUtil.post(vertx, HOST + "/roulette/", profile, headers, payload)
                .onSuccess(buffer -> {
                    log.info("Spin roulette successfully: {}", buffer);
                    profile.setNextSpinRouletteAt(System.currentTimeMillis() + Duration.ofHours(8).toMillis());
                    this.save(profile);
                })
                .onFailure(throwable -> log.error("Spin roulette failed: ", throwable));
    }

    @Override
    public void swipeCoin(String id) {
        log.info("Swipe coin with id: {}", id);

        var profile = Future.await(this.login(id));

        if (profile.canNotSwipeCoin()) {
            log.warn("Can not swipe coin: {} and nextSwipeCoinAt: {}", profile, profile.getNextSwipeCoinAt());
            return;
        }

        var payload = new JsonObject();
        payload.put("coins", RandomUtil.randomInt(1000, 1200));

        var headers = MajorUtil.getHeaders(profile, payload);

        WebUtil.post(vertx, HOST + "/swipe_coin/", profile, headers, payload)
                .onSuccess(buffer -> {
                    log.info("Swipe coin successfully: {}", buffer);
                    profile.setNextSwipeCoinAt(System.currentTimeMillis() + Duration.ofHours(8).toMillis());
                    this.save(profile);
                })
                .onFailure(throwable -> log.error("Swipe coin failed: ", throwable));
    }

    @Override
    public void puzzleDurov(String id) {
        log.info("Puzzle durov with id: {}", id);

        //
        var currentDay = MajorUtil.today();
        if (!currentDay.equals(DUROV.getKey())) {
            log.warn("Durov puzzle is not available today: {}", currentDay);
            return;
        }

        var profile = Future.await(this.login(id));

        if (profile.canNotPuzzleDurov()) {
            log.warn("Can not puzzle durov: {} and nextPuzzleDurovAt: {}", profile, profile.getNextPuzzleDurovAt());
            return;
        }

        var payload = new JsonObject();
        payload.put("choice_1", DUROV.getRight()[0]);
        payload.put("choice_2", DUROV.getRight()[1]);
        payload.put("choice_3", DUROV.getRight()[2]);
        payload.put("choice_4", DUROV.getRight()[3]);

        var headers = MajorUtil.getHeaders(profile, payload);

        WebUtil.post(vertx, HOST + "/durov/", profile, headers, payload)
                .onSuccess(buffer -> {
                    log.info("Puzzle durov successfully: {}", buffer);
                    profile.setNextPuzzleDurovAt(System.currentTimeMillis() + Duration.ofHours(24).toMillis());
                    this.save(profile);
                })
                .onFailure(throwable -> log.error("Puzzle durov failed: ", throwable));
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private void save(Profile profile) {
        PROFILES.put(profile.getId(), profile);
        log.debug("Saved profile: {}", profile);
    }

}
