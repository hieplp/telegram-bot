package dev.hieplp.telegram.bot.seed.service.impl;

import dev.hieplp.telegram.bot.common.constants.StatusCode;
import dev.hieplp.telegram.bot.common.exception.NotFoundException;
import dev.hieplp.telegram.bot.common.model.BaseResponse;
import dev.hieplp.telegram.bot.common.service.ConfigService;
import dev.hieplp.telegram.bot.common.service.impl.ConfigServiceImpl;
import dev.hieplp.telegram.bot.common.util.ThreadUtil;
import dev.hieplp.telegram.bot.common.util.TimeUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.seed.config.Profile;
import dev.hieplp.telegram.bot.seed.config.Task;
import dev.hieplp.telegram.bot.seed.service.SeedService;
import dev.hieplp.telegram.bot.seed.util.SeedUtil;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static dev.hieplp.telegram.bot.seed.verticle.SeedVerticle.PROFILES;


@Slf4j
public class SeedServiceImpl implements SeedService {

    private static final String HOST = "https://elb.seeddao.org/api/v1";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private final Vertx vertx;

    private final ConfigService configService = new ConfigServiceImpl();

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public SeedServiceImpl(Vertx vertx) {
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

    @Override
    public Future<Profile> login(String id) {
        log.info("Get user info: {}", id);
        var profile = this.getProfile(id);
        return Future.future(promise -> {
            //
            var headers = SeedUtil.getHeaders(profile);
            //
            var url = HOST + "/profile2";
            //
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get user info response: {}", buffer);

                        var data = SeedUtil.toData(buffer);

                        var storageSizeLevel = new AtomicInteger(0);
                        var upgrades = data.getJsonArray("upgrades");
                        upgrades.stream()
                                .map(JsonObject.class::cast)
                                .forEach(upgrade -> {
                                    var type = upgrade.getString("upgrade_type");
                                    if ("storage-size".equals(type)) {
                                        storageSizeLevel.set(Math.max(storageSizeLevel.get(), upgrade.getInteger("upgrade_level")));
                                    }
                                });

                        profile.setStorageSizeLevel(storageSizeLevel.get());

                        // Calculate next claimed at
                        var lastClaimStr = data.getString("last_claim");
                        Long lastClaim = TimeUtil.toMillis(lastClaimStr);
                        profile.setNextClaimedAt(lastClaim + SeedUtil.getNextMiningDuration(storageSizeLevel.get()));

                        //
                        this.save(profile);

                        promise.complete(profile);
                    })
                    .onFailure(err -> {
                        log.error("Error while getting user info", err);

                        var res = new BaseResponse(err.getMessage());
                        if (StatusCode.UNAUTHORIZED.equals(res.getStatusCode())) {
                            log.warn("Remove profile: {} because of unauthorized", id);
                            PROFILES.remove(id);
                        }

                        promise.fail(err);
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
            log.debug("It's not time to claim for profile: {}. NextClaimedAt: {}", id, profile.getNextClaimedAt());
            return;
        }

        this.claimMining(profile)
                .onSuccess(v -> log.info("Claimed mining successfully for profile: {}", id))
                .onFailure(err -> log.error("Error while claiming mining", err));
    }

    @Override
    public Future<Void> claimMining(Profile profile) {
        return Future.future(promise -> {
            log.info("Claim mining with profile: {}", profile.getId());
            //
            var payload = new JsonObject();
            //
            var headers = SeedUtil.getHeaders(profile, payload);
            //
            var url = HOST + "/seed/claim";
            //
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Claim mining successfully: {}", buffer);
                        profile.setNextClaimedAt(System.currentTimeMillis() + SeedUtil.getNextMiningDuration(profile.getStorageSizeLevel()));
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public void checkin(String id) {
        log.info("Checkin profile: {}", id);

        //
        var profile = Future.await(this.login(id));

        //
        if (profile.canNotCheckin()) {
            log.debug("It's not time to checkin for profile: {}. NextCheckinAt: {}", id, profile.getNextCheckinAt());
            return;
        }

        //
        Future.await(this.claimLoginBonus(profile));

        //
        Future.await(this.claimLoginStreak(profile));
    }

    @Override
    public Future<Void> claimLoginBonus(Profile profile) {
        log.info("Claim login bonus with profile: {}", profile.getId());
        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            //
            var headers = SeedUtil.getHeaders(profile, payload);
            //
            var url = HOST + "/login-bonuses";
            //
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Claim login bonus successfully: {}", buffer);
                        profile.setNextCheckinAt(System.currentTimeMillis() + Duration.ofHours(24).toMillis());
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> claimLoginStreak(Profile profile) {
        log.info("Claim login streak with profile: {}", profile.getId());
        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            //
            var headers = SeedUtil.getHeaders(profile, payload);
            //
            var url = HOST + "/streak-reward";
            //
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Claim login streak successfully: {}", buffer);
                        profile.setNextCheckinAt(System.currentTimeMillis() + Duration.ofHours(24).toMillis());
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
            if (task.isDone()) {
                log.debug("Task: {} is done for profile: {}", task.getName(), id);
                continue;
            }

            Future.await(this.claimTask(profile, task));
            log.debug("Claimed task: {} for profile: {}", task.getName(), id);
            ThreadUtil.sleep(2);
        }
        log.info("Claimed all tasks for profile: {}", id);
    }

    @Override
    public Future<List<Task>> getTasks(Profile profile) {
        log.info("Get tasks for profile: {}", profile.getId());
        return Future.future(promise -> {
            //
            var headers = SeedUtil.getHeaders(profile);
            //
            var url = HOST + "/tasks/progresses";
            //
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get tasks successfully: {}", buffer);
                        var data = SeedUtil.toDataArray(buffer);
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
    public Future<Void> claimTask(Profile profile, Task task) {
        log.info("Claim task: {} for profile: {}", task.getName(), profile.getId());
        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            //
            var headers = SeedUtil.getHeaders(profile, payload);
            //
            var url = HOST + "/tasks/" + task.getId();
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
