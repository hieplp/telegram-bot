package dev.hieplp.telegram.bot.cryptorank.service.impl;

import dev.hieplp.telegram.bot.common.constants.StatusCode;
import dev.hieplp.telegram.bot.common.exception.NotFoundException;
import dev.hieplp.telegram.bot.common.model.BaseResponse;
import dev.hieplp.telegram.bot.common.service.ConfigService;
import dev.hieplp.telegram.bot.common.service.impl.ConfigServiceImpl;
import dev.hieplp.telegram.bot.common.util.ThreadUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.cryptorank.config.Profile;
import dev.hieplp.telegram.bot.cryptorank.config.Task;
import dev.hieplp.telegram.bot.cryptorank.service.CryptoRankService;
import dev.hieplp.telegram.bot.cryptorank.util.CryptoRankUtil;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.List;

import static dev.hieplp.telegram.bot.cryptorank.verticle.CryptoRankVerticle.PROFILES;


@Slf4j
public class CryptoRankServiceImpl implements CryptoRankService {

    private static final String HOST = "https://api.cryptorank.io/v0/tma";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private static final String R_FARMING = "farming";
    private static final String R_STATE = "state";
    private static final String R_TIMESTAMP = "timestamp";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private final Vertx vertx;

    private final ConfigService configService = new ConfigServiceImpl();

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public CryptoRankServiceImpl(Vertx vertx) {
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

        //
        var profile = this.getProfile(id);

        var jwt = CryptoRankUtil.getJwt(profile.getQueryId());
        profile.setAccessToken(jwt);

        return Future.future(promise -> {
            //
            var headers = CryptoRankUtil.getHeaders(profile);
            //
            WebUtil.get(vertx, HOST + "/account", profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get user info successfully: {}", buffer);

                        var data = CryptoRankUtil.toData(buffer);

                        if (data.containsKey(R_FARMING)) {
                            // Ready to claim
                            var farming = data.getJsonObject(R_FARMING);

                            var farmingState = farming.getString(R_STATE);
                            profile.setActiveFarming("START".equals(farmingState));

                            var farmingStart = farming.getLong(R_TIMESTAMP);
                            profile.setNextClaimedAt(farmingStart + Duration.ofHours(6).toMillis());
                        } else {
                            // Not started yet
                            profile.setNextClaimedAt(0L);
                        }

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
    public void claim(String id) {
        log.info("Claim profile: {}", id);

        //
        var profile = Future.await(this.login(id));

        //
        if (profile.canNotClaim()) {
            log.warn("It's not time to claim for profile: {}", id);
            return;
        }

        // Claim farming
        if (profile.getActiveFarming()) {
            Future.await(this.claimFarming(profile)
                    .onSuccess(v -> log.info("Claim farming successfully for profile: {}", profile.getId()))
                    .onFailure(throwable -> log.error("Claim farming failed for profile: {}", profile.getId(), throwable)));
        }

        // Start farming
        Future.await(this.startFarming(profile)
                .onSuccess(v -> log.info("Start farming successfully for profile: {}", profile.getId()))
                .onFailure(throwable -> log.error("Start farming failed for profile: {}", profile.getId(), throwable)));
    }

    @Override
    public Future<Void> claimFarming(Profile profile) {
        log.info("Claim farming with profile: {}", profile.getId());
        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            //
            var headers = CryptoRankUtil.getHeaders(profile, payload);
            //
            WebUtil.post(vertx, HOST + "/account/end-farming", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Claim farming successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> startFarming(Profile profile) {
        log.info("Start farming with profile: {}", profile.getId());
        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            //
            var headers = CryptoRankUtil.getHeaders(profile, payload);
            //
            WebUtil.post(vertx, HOST + "/account/start-farming", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Start farming successfully: {}", buffer);
                        profile.setActiveFarming(true);
                        profile.setNextClaimedAt(System.currentTimeMillis() + Duration.ofHours(6).toMillis());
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
        var ignoredTasks = List.of(
                "connect",
                "milestone-referral-5",
                "join-chat",
                "milestone-points-10000",
                "milestone-points-25000"
        );

        //
        tasks.forEach(task -> {
            if (task.isDone()) {
                log.debug("Task: {} already done for profile: {}", task.getName(), id);
                return;
            }

            if (ignoredTasks.contains(task.getType())) {
                log.debug("Ignore task: {} for profile: {}", task.getName(), id);
                return;
            }

            Future.await(this.claimTask(profile, task));
            ThreadUtil.sleep(5);
        });
        log.info("Claimed all tasks for profile: {}", id);
    }

    @Override
    public Future<List<Task>> getTasks(Profile profile) {
        log.info("Get tasks with profile: {}", profile.getId());
        return Future.future(promise -> {
            var headers = CryptoRankUtil.getHeaders(profile);
            WebUtil.get(vertx, HOST + "/account/tasks", profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get tasks successfully: {}", buffer);
                        var data = CryptoRankUtil.toDataArray(buffer);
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
        log.info("Claim task with profile: {} and task: {}", profile.getId(), task.getName());
        return Future.future(promise -> {
            var payload = new JsonObject();
            var headers = CryptoRankUtil.getHeaders(profile, payload);
            var url = HOST + "/account/claim/task/" + task.getId();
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
