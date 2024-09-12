package dev.hieplp.telegram.bot.timefarm.service.impl;

import dev.hieplp.telegram.bot.common.constants.StatusCode;
import dev.hieplp.telegram.bot.common.exception.NotFoundException;
import dev.hieplp.telegram.bot.common.model.BaseResponse;
import dev.hieplp.telegram.bot.common.service.ConfigService;
import dev.hieplp.telegram.bot.common.service.impl.ConfigServiceImpl;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.timefarm.config.FarmInfo;
import dev.hieplp.telegram.bot.timefarm.config.FarmLevel;
import dev.hieplp.telegram.bot.timefarm.config.Profile;
import dev.hieplp.telegram.bot.timefarm.config.Task;
import dev.hieplp.telegram.bot.timefarm.service.TimeFarmService;
import dev.hieplp.telegram.bot.timefarm.util.TimeFarmUtil;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static dev.hieplp.telegram.bot.timefarm.verticle.TimeFarmVerticle.PROFILES;


@Slf4j
public class TimeFarmServiceImpl implements TimeFarmService {

    private static final String HOST = "https://tg-bot-tap.laborx.io/api/v1";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private static final String R_TOKEN = "token";
    private static final String R_INIT_DATA = "initData";
    private static final String R_PLATFORM = "platform";
    private static final String R_FARMING_DURATION_IN_SEC = "farmingDurationInSec";
    private static final String R_ACTIVE_FARMING_STARTED_AT = "activeFarmingStartedAt";
    private static final String R_INFO = "info";
    private static final String R_LEVEL = "level";
    private static final String R_DAILY_REWARD_INFO = "dailyRewardInfo";
    private static final String R_LEVEL_DESCRIPTIONS = "levelDescriptions";
    private static final String R_BALANCE_INFO = "balanceInfo";
    private static final String R_BALANCE = "balance";
    private static final String R_PRICE = "price";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private final Vertx vertx;

    private final ConfigService configService = new ConfigServiceImpl();

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public TimeFarmServiceImpl(Vertx vertx) {
        this.vertx = vertx;
    }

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
        log.info("Login profile: {}", id);

        var profile = this.getProfile(id);

        // Check if access token is still valid
        if (profile.isAccessTokenValid()) {
            log.debug("Access token is still valid: {}", profile.getAccessToken());
            return Future.succeededFuture(profile);
        }

        //
        return Future.future(promise -> {
            //
            var req = new JsonObject();
            req.put(R_INIT_DATA, profile.getQueryId());
            req.put(R_PLATFORM, "android");

            //
            var headers = TimeFarmUtil.getHeaders(req);

            //
            WebUtil.post(vertx, HOST + "/auth/validate-init/v2", profile, headers, req)
                    .onSuccess(buffer -> {
                        log.debug("Login successfully: {}", buffer);

                        final var data = TimeFarmUtil.toData(buffer);

                        //
                        var accessToken = data.getString(R_TOKEN);
                        profile.setAccessToken(accessToken);

                        //
                        var expiredAt = System.currentTimeMillis() + Duration.ofHours(16).toMillis();
                        profile.setAccessExpiredAt(expiredAt);

                        //
                        var info = data.getJsonObject(R_INFO, new JsonObject());
                        var level = info.getInteger(R_LEVEL, 0);
                        profile.setLevel(level);

                        //
                        var balanceInfo = data.getJsonObject(R_BALANCE_INFO, new JsonObject());
                        var balance = balanceInfo.getLong(R_BALANCE, 0L);
                        profile.setBalance(balance);

                        //
                        var levelDescriptions = data.getJsonArray(R_LEVEL_DESCRIPTIONS, new JsonArray());
                        profile.setFarmLevels(FarmLevel.toList(levelDescriptions));

                        this.save(profile);

                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Error while getting token", throwable);

                        var res = new BaseResponse(throwable.getMessage());
                        if (StatusCode.UNAUTHORIZED.equals(res.getStatusCode())) {
                            log.warn("Remove profile: {} because of unauthorized", profile.getId());
                            PROFILES.remove(profile.getId());
                        }

                        promise.fail(throwable);
                    });
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void claim(String id) {
        log.info("Claim profile: {}", id);

        //
        var profile = Future.await(this.login(id));

        //
        if (profile.canNotClaim()) {
            log.warn("It's not time to claim for profile: {}", id);
            return;
        }

        //
        var farmInfo = Future.await(this.getFarming(profile));

        // Start farming
        if (farmInfo.getNextClaimedAt() != 0) {
            Future.await(this.claimFarming(profile)
                    .onSuccess(res -> log.debug("Claim farming successfully: {}", res))
                    .onFailure(throwable -> log.error("Error while claiming farming", throwable)));
        }

        // Claim farming
        Future.await(this.startFarming(profile)
                .onSuccess(res -> log.debug("Start farming successfully: {}", res))
                .onFailure(throwable -> log.error("Error while starting farming", throwable)));
    }

    @Override
    public Future<FarmInfo> getFarming(Profile profile) {
        log.info("Get farm info for profile: {}", profile.getId());
        return Future.future(promise -> {
            //
            var headers = TimeFarmUtil.getHeaders(profile);

            //
            WebUtil.get(vertx, HOST + "/farming/info", profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get farm info successfully: {}", buffer);

                        final var data = TimeFarmUtil.toData(buffer);

                        //
                        var nextClaimedAt = this.getNextClaimedAt(data, profile.getNextClaimedAt());
                        profile.setNextClaimedAt(nextClaimedAt);

                        //
                        this.save(profile);

                        //
                        promise.complete(FarmInfo.builder()
                                .nextClaimedAt(nextClaimedAt)
                                .build());
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> claimFarming(Profile profile) {
        log.info("Claim farming for profile: {}", profile.getId());
        return Future.future(promise -> {
            //
            var req = new JsonObject();
            //
            var headers = TimeFarmUtil.getHeaders(profile, req);
            //
            WebUtil.post(vertx, HOST + "/farming/finish", profile, headers, req)
                    .onSuccess(buffer -> {
                        log.debug("Claim farming successfully: {}", buffer);

                        //
                        profile.setNextClaimedAt(0L);
                        this.save(profile);

                        //
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> startFarming(Profile profile) {
        log.info("Start farming for profile: {}", profile.getId());
        return Future.future(promise -> {
            //
            var req = new JsonObject();
            //
            var headers = TimeFarmUtil.getHeaders(profile, req);
            //
            WebUtil.post(vertx, HOST + "/farming/start", profile, headers, req)
                    .onSuccess(buffer -> {
                        log.debug("Start farming successfully: {}", buffer);

                        //
                        final var data = TimeFarmUtil.toData(buffer);

                        //
                        var nextClaimedAt = this.getNextClaimedAt(data, profile.getNextClaimedAt());
                        profile.setNextClaimedAt(nextClaimedAt);

                        //
                        this.save(profile);

                        //
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void checkin(String id) {
        log.info("Checkin profile: {}", id);

        //
        var profile = Future.await(this.login(id));

        //
        if (profile.canNotCheckin()) {
            log.warn("It's not time to checkin for profile: {}", id);
            return;
        }

        //
        this.claimCheckin(profile)
                .onSuccess(res -> log.debug("Claim checkin successfully: {}", res))
                .onFailure(throwable -> log.error("Error while claiming checkin", throwable));
    }

    @Override
    public Future<Void> claimCheckin(Profile profile) {
        log.info("Claim checkin for profile: {}", profile.getId());
        return Future.future(promise -> {
            //
            var req = new JsonObject();
            //
            var headers = TimeFarmUtil.getHeaders(profile, req);
            //
            WebUtil.post(vertx, HOST + "/me/onboarding/complete", profile, headers, req)
                    .onSuccess(buffer -> {
                        log.debug("Checkin successfully: {}", buffer);

                        //
                        profile.setNextCheckinAt(System.currentTimeMillis() + Duration.ofDays(1).toMillis());
                        this.save(profile);

                        //
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public void upgradeLevel(String id) {
        log.info("Upgrade profile: {}", id);

        //
        var profile = Future.await(this.login(id));

        // Check if user reached the maximum level
        var maxLevel = profile.getFarmLevels().getLast();
        if (profile.getLevel() >= maxLevel.getLevel()) {
            log.warn("User reached the maximum level: {}", maxLevel.getLevel());
            return;
        }

        //
        for (var farmLevel : profile.getFarmLevels()) {
            if (farmLevel.getLevel() <= profile.getLevel()) {
                log.debug("Skip level: {}", farmLevel.getLevel());
                continue;
            }

            if (farmLevel.getPrice() > profile.getBalance()) {
                log.warn("Not enough balance to upgrade to level: {}, balance: {} and price: {}", farmLevel.getLevel(), profile.getBalance(), farmLevel.getPrice());
                continue;
            }

            Future.await(
                    this.upgradeLevel(profile)
                            .onSuccess(res -> {
                                log.debug("Upgrade level successfully: {}", res);
                                profile.setLevel(farmLevel.getLevel());
                                profile.setBalance(profile.getBalance() - farmLevel.getPrice());
                            })
                            .onFailure(throwable -> log.error("Error while upgrading level", throwable))
            );
        }
    }

    @Override
    public Future<Void> upgradeLevel(Profile profile) {
        log.info("Upgrade level for profile: {}", profile.getId());
        return Future.future(promise -> {
            //
            var req = new JsonObject();
            //
            var headers = TimeFarmUtil.getHeaders(profile, req);
            //
            WebUtil.post(vertx, HOST + "/me/level/upgrade", profile, headers, req)
                    .onSuccess(buffer -> {
                        log.info("Upgrade level successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public void claimTasks(String id) {
        log.info("Claim tasks for profile: {}", id);

        //
        var profile = Future.await(this.login(id));

        //
        var tasks = Future.await(this.getTasks(profile));

        //
        for (var task : tasks) {
            switch (task.getStatus()) {
                case "CLAIMED" -> log.debug("Task: {} already claimed", task.getTitle());
                case "COMPLETED" -> Future.await(this.claimTask(profile, task));
                case "SUBMITTED" -> log.debug("Task: {} already submitted", task.getTitle());
                default -> {
                    log.debug("Task: {} is not completed yet", task.getTitle());

                    // Submit task
                    Future.await(this.submitTask(profile, task));

                    // Get task
                    var taskInfo = Future.await(this.getTask(profile, task.getId()));

                    // Claim task
                    if ("COMPLETED".equals(taskInfo.getStatus())) {
                        Future.await(this.claimTask(profile, taskInfo));
                    } else {
                        log.warn("Task: {} is not completed yet", taskInfo.getTitle());
                    }
                }
            }
        }
        log.info("Claim tasks successfully for profile: {}", profile.getId());
    }

    @Override
    public Future<List<Task>> getTasks(Profile profile) {
        log.info("Get tasks for profile: {}", profile.getId());
        return Future.future(promise -> {
            //
            var headers = TimeFarmUtil.getHeaders(profile);
            //
            WebUtil.get(vertx, HOST + "/tasks", profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get tasks successfully: {}", buffer);
                        var tasks = TimeFarmUtil.toDataArray(buffer)
                                .stream()
                                .map(JsonObject.class::cast)
                                .filter(data -> !"TELEGRAM".equalsIgnoreCase(data.getString("type")))
                                .map(Task::new)
                                .toList();
                        promise.complete(tasks);
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Task> getTask(Profile profile, String taskId) {
        log.info("Get task: {} for profile: {}", taskId, profile.getId());
        return Future.future(promise -> {
            //
            var headers = TimeFarmUtil.getHeaders(profile);
            //
            WebUtil.get(vertx, HOST + "/tasks/" + taskId, profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get task successfully: {}", buffer);
                        var data = TimeFarmUtil.toData(buffer);
                        promise.complete(new Task(data));
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> submitTask(Profile profile, Task task) {
        log.info("Submit task: {} for profile: {}", task.getId(), profile.getId());
        return Future.future(promise -> {
            //
            var req = new JsonObject();
            //
            var headers = TimeFarmUtil.getHeaders(profile, req);
            //
            WebUtil.post(vertx, HOST + "/tasks/" + task.getId() + "/submissions", profile, headers, req)
                    .onSuccess(buffer -> {
                        log.debug("Submit task successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> claimTask(Profile profile, Task task) {
        log.info("Claim task: {} for profile: {}", task.getId(), profile.getId());
        return Future.future(promise -> {
            //
            var req = new JsonObject();
            //
            var headers = TimeFarmUtil.getHeaders(profile, req);
            //
            WebUtil.post(vertx, HOST + "/tasks/" + task.getId() + "/claims", profile, headers, req)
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

    private Long getNextClaimedAt(JsonObject body, Long currentNextClaimedAt) {
        var farmingDurationInSec = body.getLong(R_FARMING_DURATION_IN_SEC);
        var activeFarmingStartedAt = body.getString(R_ACTIVE_FARMING_STARTED_AT);
        if (ObjectUtils.isEmpty(farmingDurationInSec) || ObjectUtils.isEmpty(activeFarmingStartedAt)) {
            return currentNextClaimedAt;
        }
        var milliseconds = Instant.parse(activeFarmingStartedAt).toEpochMilli();
        return milliseconds + Duration.ofSeconds(farmingDurationInSec).toMillis();
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

}
