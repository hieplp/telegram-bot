package dev.hieplp.telegram.bot.bits.service.impl;

import dev.hieplp.telegram.bot.bits.config.Profile;
import dev.hieplp.telegram.bot.bits.config.Task;
import dev.hieplp.telegram.bot.bits.service.BitsService;
import dev.hieplp.telegram.bot.bits.util.BitsUtil;
import dev.hieplp.telegram.bot.common.constants.StatusCode;
import dev.hieplp.telegram.bot.common.exception.NotFoundException;
import dev.hieplp.telegram.bot.common.model.BaseResponse;
import dev.hieplp.telegram.bot.common.service.ConfigService;
import dev.hieplp.telegram.bot.common.service.impl.ConfigServiceImpl;
import dev.hieplp.telegram.bot.common.util.ThreadUtil;
import dev.hieplp.telegram.bot.common.util.TimeUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.List;
import java.util.Set;

import static dev.hieplp.telegram.bot.bits.verticle.BitsVerticle.PROFILES;


@Slf4j
public class BitsServiceImpl implements BitsService {

    private static final String HOST = "https://api-bits.apps-tonbox.me/api/v1";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private final Vertx vertx;

    private final ConfigService configService = new ConfigServiceImpl();

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public BitsServiceImpl(Vertx vertx) {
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

        if (profile.isAccessTokenValid()) {
            log.debug("Access token is valid for profile: {}", id);
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            payload.put("data", profile.getQueryId());
            payload.put("device", "Windows");

            //
            var headers = BitsUtil.getHeaders(payload);

            //
            WebUtil.post(vertx, HOST + "/auth", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Get user info successfully: {}", buffer);

                        var data = BitsUtil.toData(buffer);

                        //
                        var token = data.getString("token");
                        profile.setAccessToken(token);
                        profile.setAccessExpiredAt(System.currentTimeMillis() + Duration.ofHours(4).toMillis());

                        this.save(profile);

                        //
                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Error while getting user info", throwable);

                        var res = new BaseResponse(throwable.getMessage());
                        if (StatusCode.INTERNAL_SERVER_ERROR.equals(res.getStatusCode())) {
                            log.warn("Remove profile: {} because of unauthorized", id);
                            PROFILES.remove(id);
                        }

                        promise.fail(throwable);
                    });
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void trade(String id) {
        log.info("Trade with profile: {}", id);

        //
        var profile = Future.await(this.login(id));

        //
        if (profile.canNotTrade()) {
            log.warn("It's not time to trade for profile: {}. NextTradeAt: {}", id, profile.getNextTradeAt());
            return;
        }

        //
        profile = Future.await(this.getTrade(profile));

        //
        if (profile.canNotTrade()) {
            log.warn("It's still not time to trade for profile: {}. NextTradeAt: {}", id, profile.getNextTradeAt());
            return;
        }

        this.trade(profile)
                .onSuccess(v -> log.info("Trade successfully for profile: {}", id))
                .onFailure(throwable -> log.error("Trade failed for profile: {}", id, throwable));
    }

    @Override
    public Future<Profile> getTrade(Profile profile) {
        log.info("Get trade with profile: {}", profile.getId());
        return Future.future(promise -> {
            //
            var headers = BitsUtil.getHeaders(profile);
            //
            var url = HOST + "/passive?access_token=" + profile.getAccessToken();
            //
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get trade successfully: {}", buffer);
                        var passiveIncome = BitsUtil.toData(buffer);
                        BitsUtil.appendTradeInfo(passiveIncome, profile);
                        this.save(profile);
                        promise.complete(profile);
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> trade(Profile profile) {
        return Future.future(promise -> {
            log.info("Claim trade with profile: {}", profile.getId());
            //
            var headers = BitsUtil.getHeaders(profile);
            //
            var url = HOST + "/passive/start?access_token=" + profile.getAccessToken();
            //
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Claim trade successfully: {}", buffer);
                        var passiveIncome = BitsUtil.toData(buffer);
                        BitsUtil.appendTradeInfo(passiveIncome, profile);
                        this.save(profile);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void checkIn(String id) {
        log.info("Check in with profile: {}", id);

        //
        var profile = Future.await(this.login(id));

        //
        if (profile.canNotCheckIn()) {
            log.warn("It's not time to check in for profile: {}. NextCheckInAt: {}", id, profile.getNextCheckInAt());
            return;
        }

        //
        var position = Future.await(this.getCheckIn(profile));

        if (position < 0) {
            log.warn("It's not time to check in for profile: {}. Position: {}", id, position);
            return;
        }

        //
        this.checkIn(profile, position)
                .onSuccess(v -> log.info("Check in successfully for profile: {}", id))
                .onFailure(throwable -> log.error("Check in failed for profile: {}", id, throwable));
    }

    @Override
    public Future<Integer> getCheckIn(Profile profile) {
        log.info("Get check in with profile: {}", profile.getId());
        return Future.future(promise -> {
            var headers = BitsUtil.getHeaders(profile);
            var url = HOST + "/daily-reward?access_token=" + profile.getAccessToken();
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get check in successfully: {}", buffer);

                        var data = BitsUtil.toData(buffer);

                        var unlockedAt = data.getString("unlockedAt");
                        var unlocked = TimeUtil.toMillis(unlockedAt);
                        if (System.currentTimeMillis() < unlocked) {
                            log.warn("It's not time to check in for profile: {}. UnlockedAt: {}", profile.getId(), unlockedAt);
                            promise.complete(-1);
                            return;
                        }

                        var dailyRewards = data.getJsonArray("dailyRewards");
                        var position = dailyRewards.stream()
                                .map(JsonObject.class::cast)
                                .filter(r -> {
                                    var status = r.getString("status");
                                    var ignoredStatus = Set.of(
                                            "Unlocking",
                                            "Collected",
                                            "Locked"
                                    );
                                    return !ignoredStatus.contains(status);
                                })
                                .map(r -> r.getInteger("position", -1))
                                .findFirst()
                                .orElse(-1);

                        promise.complete(position);
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> checkIn(Profile profile, Integer position) {
        log.info("Check in with profile: {} and position: {}", profile.getId(), position);
        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            //
            var headers = BitsUtil.getHeaders(profile, payload);
            //
            var url = HOST + "/daily-reward/" + position + "/collect?access_token=" + profile.getAccessToken();
            //
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Check in successfully: {}", buffer);
                        profile.setNextCheckInAt(System.currentTimeMillis() + Duration.ofHours(24).toMillis());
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
        var tasks = Future.await(this.getTasks(profile));

        //
        tasks.forEach(task -> {
            log.debug("Claim task: {} for profile: {}", task.getName(), id);

            if (!"None".equals(task.getStatus()) && !"Processing".equals(task.getStatus())) {
                log.debug("Task: {} already done for profile: {}", task.getName(), id);
                return;
            }

            if ("None".equals(task.getStatus())) {
                Future.await(this.startTask(profile, task));
                ThreadUtil.sleep(5);
            }

            //
            Future.await(this.claimTask(profile, task));
            ThreadUtil.sleep(5);
        });
        log.info("Claimed all tasks for profile: {}", id);
    }

    @Override
    public Future<List<Task>> getTasks(Profile profile) {
        log.info("Get tasks with profile: {}", profile.getId());
        return Future.future(promise -> {
            //
            var headers = BitsUtil.getHeaders(profile);
            //
            var url = HOST + "/socialtasks?access_token=" + profile.getAccessToken();
            //
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get tasks successfully: {}", buffer);
                        var data = BitsUtil.toDataArray(buffer);
                        var tasks = data.stream()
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
            var headers = BitsUtil.getHeaders(profile, payload);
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
            payload.put("access_token", profile.getAccessToken());
            payload.put("name", task.getName());
            //
            var headers = BitsUtil.getHeaders(profile, payload);
            //
            var url = HOST + "/socialtask/claim?access_token=" + profile.getAccessToken();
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
