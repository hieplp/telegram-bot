package dev.hieplp.telegram.bot.ageofmars.service.impl;

import dev.hieplp.telegram.bot.ageofmars.config.*;
import dev.hieplp.telegram.bot.ageofmars.service.AgeOfMarsService;
import dev.hieplp.telegram.bot.ageofmars.util.AgeOfMarsUtil;
import dev.hieplp.telegram.bot.common.constants.StatusCode;
import dev.hieplp.telegram.bot.common.model.BaseResponse;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.Comparator;
import java.util.List;

import static dev.hieplp.telegram.bot.ageofmars.verticle.AgeOfMarsVerticle.PROFILES;

@Slf4j
@RequiredArgsConstructor
public class AgeOfMarsServiceImpl implements AgeOfMarsService {

    private static final String HOST = "https://api-clicker.ageofmars.io/v1";

    private static final String R_WEB_APP = "Webapp";

    private static final String R_IS_DAILY_REWARD_CLAIMED = "isDailyRewardClaimed";

    private static final String R_STATE = "state";
    private static final String R_TIMINGS = "timings";
    private static final String R_FINISH = "finish";

    private static final String S_IDLING = "idling";
    private static final String S_FARMING = "farming";

    private static final String R_INIT_DATA = "initData";

    private static final String R_TOKEN = "token";
    private static final String R_ACCESS_TOKEN = "accessToken";
    private static final String R_REFRESH_TOKEN = "refreshToken";

    private static final String R_RECEIVED = "received";

    private static final String R_BALANCES = "balances";
    private static final String R_ENERGY = "energy";

    private static final String R_MAX_TAPS = "maxTaps";
    private static final String R_AVAILABLE_TAPS = "availableTaps";
    private static final String R_TAPS_RECOVER_PER_SEC = "tapsRecoverPerSec";
    private static final String R_TAPS = "taps";

    private static final String R_BOOST = "boost";
    private static final String R_DETAIL = "detail";

    private static final String R_COLLECTOR = "collector";
    private static final String R_STATUS = "status";

    private static final String S_PENDING = "pending";
    private static final String S_COMPLETED = "completed";
    private static final String S_PROCESSED = "processed";
    private static final String S_IN_WORK = "in_work";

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

        if (profile.isRefreshTokenExpired()) {
            log.debug("Profile refresh token is expired: {}", profile.getId());
            return this.renewRefreshToken(profile);
        }

        log.debug("Profile access token is expired: {}", profile);
        return renewAccessToken(profile);
    }

    @Override
    public Future<Profile> renewAccessToken(Profile profile) {
        log.info("Renew access token for profile: {}", profile.getId());
        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            payload.put(R_TOKEN, profile.getRefreshToken());

            //
            var headers = AgeOfMarsUtil.getHeaders(profile, payload);

            //
            WebUtil.post(vertx, HOST + "/auth/refresh", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.info("Renew access token successfully with response: {}", buffer);
                        var data = AgeOfMarsUtil.toData(buffer);

                        profile.setAccessToken(data.getString(R_ACCESS_TOKEN));
                        profile.setAccessExpiredAt(System.currentTimeMillis() + Duration.ofDays(7).toMillis());

                        this.save(profile);

                        promise.complete(profile);
                    })
                    .onFailure(err -> {
                        var res = new BaseResponse(err.getMessage());
                        log.error("Login failed with response: {}", res);
                        if (StatusCode.BAD_REQUEST.equals(res.getStatusCode())) {
                            log.warn("Retry login with id: {}", profile.getId());
                            var newProfile = Future.await(this.renewRefreshToken(profile));
                            promise.complete(newProfile);
                        } else {
                            promise.fail(err);
                        }
                    });
        });
    }

    @Override
    public Future<Profile> renewRefreshToken(Profile profile) {
        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            payload.put(R_INIT_DATA, profile.getQueryId());

            //
            var headers = AgeOfMarsUtil.getHeaders(payload);

            //
            WebUtil.post(vertx, HOST + "/auth/login", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.info("Login successfully with response: {}", buffer);

                        var data = AgeOfMarsUtil.toData(buffer);

                        profile.setAccessToken(data.getString(R_ACCESS_TOKEN));
                        profile.setAccessExpiredAt(System.currentTimeMillis() + Duration.ofDays(7).toMillis());

                        profile.setRefreshToken(data.getString(R_REFRESH_TOKEN));
                        profile.setRefreshExpiredAt(System.currentTimeMillis() + Duration.ofDays(30).toMillis());

                        this.save(profile);

                        promise.complete(profile);
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void claim(String id) {
        log.info("Claim reward with id: {}", id);

        var profile = Future.await(this.login(id));

        if (profile.canNotClaim()) {
            log.warn("Can not claim reward: {} and nextClaimAt: {}", profile.getId(), profile.getNextClaimAt());
            return;
        }

        var miningInfo = Future.await(this.getMiningInfo(profile));
        switch (miningInfo.getCollectorStatus()) {
            case S_IN_WORK -> log.info("Collector is in work: {}", profile.getId());
            case S_COMPLETED -> {
                log.info("Collector is completed: {}", profile.getId());
                this.claimCollector(profile)
                        .onSuccess(v -> log.info("Claim collector successfully: {}", profile))
                        .onFailure(throwable -> log.error("Claim collector failed: ", throwable));
            }
            case S_PENDING -> {
                log.info("Collector is pending: {}", profile.getId());
                Future.await(this.claimTaps(profile, miningInfo.getAvailableTaps())
                        .onSuccess(v -> log.info("Claim taps successfully: {}", profile))
                        .onFailure(throwable -> log.error("Claim taps failed: ", throwable)));

                this.startCollector(profile)
                        .onSuccess(v -> log.info("Start collector successfully: {}", profile))
                        .onFailure(throwable -> log.error("Start collector failed: ", throwable));
            }
        }
    }

    @Override
    public Future<MiningInfo> getMiningInfo(Profile profile) {
        log.info("Get mining info for profile: {}", profile.getId());
        return Future.future(promise -> {
            var headers = AgeOfMarsUtil.getHeaders(profile);
            WebUtil.get(vertx, HOST + "/clicker/info", profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get mining info successfully: {}", buffer);
                        var data = AgeOfMarsUtil.toData(buffer);

                        var balance = data.getJsonObject(R_BALANCES);
                        var energy = AgeOfMarsUtil.toLong(balance, R_ENERGY);

                        var maxTaps = data.getInteger(R_MAX_TAPS, 0);
                        var availableTaps = data.getInteger(R_AVAILABLE_TAPS, 0);
                        var tapsRecoverPerSec = data.getDouble(R_TAPS_RECOVER_PER_SEC, 0D);

                        var collector = data.getJsonObject(R_COLLECTOR);
                        var collectorStatus = collector.getString(R_STATUS);

                        this.save(profile);

                        promise.complete(MiningInfo.builder()
                                .energy(energy)
                                .maxTaps(maxTaps)
                                .availableTaps(availableTaps)
                                .tapRecoverPerSec(tapsRecoverPerSec)
                                .collectorStatus(collectorStatus)
                                .build());
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> startCollector(Profile profile) {
        log.info("Start collector for profile: {}", profile.getId());
        return Future.future(promise -> {
            var payload = new JsonObject();
            var headers = AgeOfMarsUtil.getHeaders(profile, payload);
            WebUtil.post(vertx, HOST + "/collector/start", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Start collector successfully: {}", buffer);
                        profile.setNextClaimAt(System.currentTimeMillis() + Duration.ofHours(8).toMillis());
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> claimCollector(Profile profile) {
        log.info("Claim collector for profile: {}", profile.getId());
        return Future.future(promise -> {
            var payload = new JsonObject();
            var headers = AgeOfMarsUtil.getHeaders(profile, payload);
            WebUtil.post(vertx, HOST + "/collector/claim", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Claim collector successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> claimTaps(Profile profile, Integer taps) {
        log.info("Claim taps for profile: {} and taps: {}", profile.getId(), taps);
        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            payload.put(R_TAPS, taps);

            //
            var headers = AgeOfMarsUtil.getHeaders(profile, payload);

            //
            WebUtil.post(vertx, HOST + "/clicker/taps", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Claim taps successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public void claimCheckin(String id) {
        log.info("Claim checkin with id: {}", id);

        //
        var profile = Future.await(this.login(id));

        //
        if (profile.canNotCheckin()) {
            log.warn("Can not claim checkin: {} and nextCheckinAt: {}", profile.getId(), profile.getNextCheckinAt());
            return;
        }

        //
        var status = Future.await(this.getCheckinStatus(profile));

        if (status) {
            log.warn("Checkin is already claimed: {}", id);
            return;
        }

        //
        this.checkin(profile)
                .onSuccess(v -> log.info("Claim checkin successfully: {}", id))
                .onFailure(throwable -> log.error("Claim checkin failed: {}", id, throwable));
    }

    @Override
    public Future<Boolean> getCheckinStatus(Profile profile) {
        log.info("Get checkin status for profile: {}", profile.getId());
        return Future.future(promise -> {
            //
            var headers = AgeOfMarsUtil.getHeaders(profile);

            //
            WebUtil.get(vertx, HOST + "/daily-bonus", profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get checkin status successfully: {}", buffer);
                        var data = AgeOfMarsUtil.toData(buffer);
                        var isDailyRewardClaimed = data.getBoolean(R_RECEIVED, false);
                        promise.complete(isDailyRewardClaimed);
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> checkin(Profile profile) {
        log.info("Checkin for profile: {}", profile.getId());
        return Future.future(promise -> {
            //
            var headers = AgeOfMarsUtil.getHeaders(profile);

            //
            WebUtil.get(vertx, HOST + "/daily-bonus/get", profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Checkin successfully: {}", buffer);
                        profile.setNextCheckinAt(System.currentTimeMillis() + Duration.ofDays(1).toMillis());
                        this.save(profile);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public void claimTasks(String id) {
        log.info("Claim tasks with id: {}", id);

        //
        var profile = Future.await(this.login(id));

        //
        var tasks = Future.await(this.getTasks(profile));

        //
        for (var task : tasks) {
            switch (task.getStatus()) {
                case S_PENDING -> {
                    var taskStatus = Future.await(this.checkTask(profile, task)
                            .onSuccess(v -> log.info("Check task successfully: {} and status: {}", task.getTitle(), v))
                            .onFailure(throwable -> log.error("Check task failed: ", throwable)));
                    if (S_COMPLETED.equals(taskStatus)) {
                        Future.await(this.claimTask(profile, task)
                                .onSuccess(v -> log.info("Claim task successfully: {} after check", task.getTitle()))
                                .onFailure(throwable -> log.error("Claim task failed: ", throwable)));
                    }
                }

                case S_COMPLETED -> {
                    Future.await(this.claimTask(profile, task)
                            .onSuccess(v -> log.info("Claim task successfully: {}", task.getTitle()))
                            .onFailure(throwable -> log.error("Claim task failed: ", throwable)));
                }
                case S_PROCESSED -> log.info("Task is already completed: {}", task);
            }
        }
    }

    @Override
    public Future<List<Task>> getTasks(Profile profile) {
        log.info("Get tasks for profile: {}", profile.getId());
        return Future.future(promise -> {
            var headers = AgeOfMarsUtil.getHeaders(profile);
            WebUtil.get(vertx, HOST + "/tasks", profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get tasks successfully: {}", buffer);
                        var data = AgeOfMarsUtil.toDataArray(buffer);
                        var tasks = data.stream().map(JsonObject.class::cast)
                                .map(Task::new)
                                .toList();
                        promise.complete(tasks);
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<String> checkTask(Profile profile, Task task) {
        log.info("Check task for profile: {} and task: {}", profile.getId(), task);
        return Future.future(promise -> {
            var headers = AgeOfMarsUtil.getHeaders(profile);
            var url = HOST + "/tasks/check?id=" + task.getTaskId();
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Check task successfully: {}", buffer);
                        var data = AgeOfMarsUtil.toData(buffer);
                        var status = data.getString("status");
                        promise.complete(status);
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> claimTask(Profile profile, Task task) {
        log.info("Claim task for profile: {} and task: {}", profile.getId(), task);
        return Future.future(promise -> {
            var headers = AgeOfMarsUtil.getHeaders(profile);
            var url = HOST + "/tasks/reward?id=" + task.getTaskId();
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Claim task successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public void upgrade(String id) {
        log.info("Upgrade with id: {}", id);

        //
        var profile = Future.await(this.login(id));

        //
        var miningInfo = Future.await(this.getMiningInfo(profile));

        //
        var energy = miningInfo.getEnergy();
        while (energy > 0) {
            //
            var boostInfo = Future.await(this.getBoostInfo(profile));

            var tapEnergy = boostInfo.getTap().getNextEnergy();
            var collectorEnergy = boostInfo.getCollector().getNextEnergy();

            if (tapEnergy > energy && collectorEnergy > energy) {
                log.warn("Not enough energy to upgrade: {}, energy: {}", profile.getId(), energy);
                break;
            }

            //
            if (tapEnergy <= energy) {
                Future.await(this.upgradeTap(profile, boostInfo.getTap())
                        .onSuccess(v -> log.info("Upgrade tap successfully: {}", profile))
                        .onFailure(throwable -> log.error("Upgrade tap failed: ", throwable)));
                energy -= boostInfo.getTap().getNextEnergy();
            }

            //
            if (collectorEnergy <= energy) {
                Future.await(this.upgradeCollector(profile, boostInfo.getCollector())
                        .onSuccess(v -> log.info("Upgrade collector successfully: {}", profile))
                        .onFailure(throwable -> log.error("Upgrade collector failed: ", throwable)));
                energy -= boostInfo.getCollector().getNextEnergy();
            }
        }
        log.info("Upgrade completed: {}", profile.getId());
    }

    @Override
    public Future<BoostInfo> getBoostInfo(Profile profile) {
        log.info("Get boost info for profile: {}", profile.getId());
        return Future.future(promise -> {
            var headers = AgeOfMarsUtil.getHeaders(profile);
            WebUtil.get(vertx, HOST + "/boosts", profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get boost info successfully: {}", buffer);
                        var data = AgeOfMarsUtil.toData(buffer);

                        // Find min tap
                        var tapInfo = data.getJsonArray(R_TAPS)
                                .stream()
                                .map(JsonObject.class::cast)
                                .map(TapInfo::new)
                                .filter(t -> !"multiTap".equals(t.getId()))
                                .min(Comparator.comparing(TapInfo::getLevel))
                                .orElse(null);

                        // Find min collector
                        var collectorInfo = data.getJsonArray(R_COLLECTOR)
                                .stream()
                                .map(JsonObject.class::cast)
                                .map(CollectorInfo::new)
                                .min(Comparator.comparing(CollectorInfo::getLevel))
                                .orElse(null);

                        promise.complete(BoostInfo.builder()
                                .tap(tapInfo)
                                .collector(collectorInfo)
                                .build());
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> upgradeTap(Profile profile, TapInfo tapInfo) {
        log.info("Upgrade tap for profile: {} and tap: {}", profile.getId(), tapInfo);
        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            payload.put(R_BOOST, tapInfo.getId());

            //
            var headers = AgeOfMarsUtil.getHeaders(profile, payload);

            //
            WebUtil.post(vertx, HOST + "/boosts/upgrade", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Upgrade tap successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> upgradeCollector(Profile profile, CollectorInfo collectorInfo) {
        log.info("Upgrade collector for profile: {} and collector: {}", profile.getId(), collectorInfo);
        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            payload.put(R_DETAIL, collectorInfo.getId());

            //
            var headers = AgeOfMarsUtil.getHeaders(profile, payload);

            //
            WebUtil.post(vertx, HOST + "/collector/detail/upgrade", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Upgrade collector successfully: {}", buffer);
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
