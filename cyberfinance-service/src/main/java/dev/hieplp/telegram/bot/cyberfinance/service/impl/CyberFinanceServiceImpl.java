package dev.hieplp.telegram.bot.cyberfinance.service.impl;

import dev.hieplp.telegram.bot.common.constants.StatusCode;
import dev.hieplp.telegram.bot.common.model.BaseResponse;
import dev.hieplp.telegram.bot.common.util.ThreadUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.cyberfinance.config.Profile;
import dev.hieplp.telegram.bot.cyberfinance.config.Task;
import dev.hieplp.telegram.bot.cyberfinance.service.CyberFinanceService;
import dev.hieplp.telegram.bot.cyberfinance.util.CyberFinanceUtil;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.List;

import static dev.hieplp.telegram.bot.cyberfinance.verticle.CyberFinanceVerticle.PROFILES;

@Slf4j
@RequiredArgsConstructor
public class CyberFinanceServiceImpl implements CyberFinanceService {

    private static final String HOST = "https://api.cyberfin.xyz/api/v1";

    private static final String R_INIT_DATA = "initData";
    private static final String R_UUID = "uuid";
    private static final String R_ACCESS_TOKEN = "accessToken";
    private static final String R_TITLE = "title";
    private static final String R_CRACK_TIME = "crackTime";
    private static final String R_MINING_DATA = "miningData";
    private static final String R_IS_ACTIVE = "isActive";
    private static final String R_TYPE = "type";
    private static final String R_AMOUNT_LEFT_TO_VIEW = "amountLeftToView";
    private static final String R_USER_DATA = "userData";
    private static final String R_BALANCE = "balance";
    private static final String R_HAMMER_PRICE = "hammerPrice";
    private static final String R_BOOST_TYPE = "boostType";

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
            var headers = CyberFinanceUtil.getHeaders(payload);

            //
            WebUtil.post(vertx, HOST + "/game/initdata", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.info("Login success: {}", buffer);

                        //
                        var data = CyberFinanceUtil.toData(buffer);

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
    public void claim(String id) {
        log.info("Claim reward with id: {}", id);

        var profile = Future.await(this.login(id));

        if (profile.canNotClaim()) {
            log.warn("Can not claim reward: {} and nextClaimAt: {}", profile, profile.getNextClaimAt());
            return;
        }

        Future.await(this.getMiningInfo(profile));

        if (profile.canNotClaim()) {
            log.warn("Still can not claim reward: {} and nextClaimAt: {}", profile, profile.getNextClaimAt());
            return;
        }

        this.claimMining(profile)
                .onSuccess(v -> log.info("Claim reward successfully: {}", profile))
                .onFailure(throwable -> log.error("Claim reward failed: ", throwable));
    }

    @Override
    public Future<Void> getMiningInfo(Profile profile) {
        log.info("Get mining info for profile: {}", profile);
        return Future.future(promise -> {
            var headers = CyberFinanceUtil.getHeaders(profile);
            WebUtil.get(vertx, HOST + "/game/mining/gamedata", profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get mining info successfully: {}", buffer);
                        var data = CyberFinanceUtil.toData(buffer);

                        var miningData = data.getJsonObject(R_MINING_DATA);
                        var crackTime = miningData.getLong(R_CRACK_TIME, 0L);
                        profile.setNextClaimAt(Duration.ofSeconds(crackTime).toMillis());

                        var userData = data.getJsonObject(R_USER_DATA);
                        var balanceStr = userData.getString(R_BALANCE, "0");
                        profile.setBalance(Long.parseLong(balanceStr));

                        this.save(profile);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> claimMining(Profile profile) {
        log.info("Claim mining for profile: {}", profile);
        return Future.future(promise -> {
            var headers = CyberFinanceUtil.getHeaders(profile);
            WebUtil.get(vertx, HOST + "/mining/claim", profile, headers)
                    .onSuccess(buffer -> {
                        log.info("Claim mining successfully: {}", buffer);
                        var data = CyberFinanceUtil.toData(buffer);
                        var crackTime = data.getLong(R_CRACK_TIME, 0L);
                        profile.setNextClaimAt(Duration.ofSeconds(crackTime).toMillis());
                        this.save(profile);
                        log.info("Next claim at: {}", profile.getNextClaimAt());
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
        final var tasks = Future.await(this.getTasks(profile));
        tasks.forEach(task -> {
            Future.await(this.claimTask(profile, task)
                    .onSuccess(v -> log.info("Claim task successfully: {}", task))
                    .onFailure(throwable -> log.error("Claim task failed: {}", task, throwable)));
            log.info("Claimed task: {}. Wait for 5 seconds", task);
            ThreadUtil.sleep(Duration.ofSeconds(5).toMillis());
        });
        log.info("All tasks claimed successfully: {}", profile.getId());

        //
        profile.setNextTaskAt(System.currentTimeMillis() + Duration.ofDays(1).toMillis());
        this.save(profile);
    }

    @Override
    public Future<List<Task>> getTasks(Profile profile) {
        log.info("Get tasks for profile: {}", profile);
        return Future.future(promise -> {
            var headers = CyberFinanceUtil.getHeaders(profile);
            WebUtil.get(vertx, HOST + "/gametask/all", profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get tasks successfully: {}", buffer);
                        var data = CyberFinanceUtil.toDataArray(buffer);
                        var list = data.stream()
                                .map(datum -> (JsonObject) datum)
                                .filter(js -> js.getBoolean(R_IS_ACTIVE, true))
                                .filter(js -> !"ONCHAIN_BALANCE".equals(js.getString(R_TYPE)) && !"ONCHAIN_TX_COUNT".equals(js.getString(R_TYPE)))
                                .map(js -> Task.builder()
                                        .taskId(js.getString(R_UUID))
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
            //
            var headers = CyberFinanceUtil.getHeaders(profile, payload);
            //
            WebUtil.patch(vertx, HOST + "/gametask/complete/" + task.getTaskId(), profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Claim task successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(err -> {
                        var res = new BaseResponse(err.getMessage());
                        if (StatusCode.BAD_REQUEST.equals(res.getStatusCode())) {
                            log.warn("Task already claimed or can not claim: {}", task);
                            promise.complete();
                        } else if (StatusCode.INTERNAL_SERVER_ERROR.equals(res.getStatusCode())) {
                            log.warn("Task can not claim: {}", task);
                            promise.complete();
                        } else {
                            log.error("Claim task failed: ", err);
                            promise.fail(err);
                        }
                    });
        });
    }

    @Override
    public void claimAds(String id) {
        log.info("Claim ads with id: {}", id);

        //
        final var profile = Future.await(this.login(id));

        //
        if (profile.canNotWatchAds()) {
            log.warn("Can not claim ads: {} and nextAdsAt: {}", profile, profile.getNextAdsAt());
            return;
        }

        //
        final var ads = Future.await(this.getAds(profile));

        //
        for (var i = 0; i < ads; i++) {
            Future.await(this.watchAds(profile)
                    .onSuccess(v -> log.info("Watch ads successfully: {}", profile.getId()))
                    .onFailure(throwable -> log.error("Watch ads failed: {}", profile.getId(), throwable)));
            log.info("Watched ads: {}. Wait for 15 seconds", i);
            ThreadUtil.sleep(Duration.ofSeconds(15).toMillis());
        }

        //
        log.info("All ads claimed successfully: {}", profile.getId());
        profile.setNextAdsAt(System.currentTimeMillis() + Duration.ofHours(8).toMillis());
        this.save(profile);
    }

    @Override
    public Future<Integer> getAds(Profile profile) {
        log.info("Get ads for profile: {}", profile);
        return Future.future(promise -> {
            var headers = CyberFinanceUtil.getHeaders(profile);
            WebUtil.get(vertx, HOST + "/ads/count", profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get ads successfully: {}", buffer);
                        var data = CyberFinanceUtil.toData(buffer);
                        var ads = data.getInteger(R_AMOUNT_LEFT_TO_VIEW, 0);
                        promise.complete(ads);
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> watchAds(Profile profile) {
        return Future.future(promise -> {
            var payload = new JsonObject();
            var headers = CyberFinanceUtil.getHeaders(profile, payload);
            WebUtil.post(vertx, HOST + "/ads/log", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Watch ads successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public void boost(String id) {
        log.info("Boost with id: {}", id);

        //
        final var profile = Future.await(this.login(id));

        //
        Future.await(this.getMiningInfo(profile));

        //
        var hammerPrice = Future.await(this.getBoostInfo(profile));

        //
        while (profile.getBalance() >= hammerPrice) {
            Future.await(this.buyBoost(profile)
                    .onSuccess(v -> log.info("Buy boost successfully: {}", profile.getId()))
                    .onFailure(throwable -> log.error("Buy boost failed: {}", profile.getId(), throwable)));
            profile.setBalance(profile.getBalance() - hammerPrice);
            log.info("Bought boost: {}. Wait for 5 seconds", profile.getId());
            ThreadUtil.sleep(Duration.ofSeconds(5).toMillis());
        }

        //
        log.info("All boosts bought successfully: {}", profile.getId());
        this.save(profile);
    }

    @Override
    public Future<Long> getBoostInfo(Profile profile) {
        log.info("Get boost info for profile: {}", profile.getId());
        return Future.future(promise -> {
            var headers = CyberFinanceUtil.getHeaders(profile);
            WebUtil.get(vertx, HOST + "/mining/boost/info", profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get boost info successfully: {}", buffer);
                        var data = CyberFinanceUtil.toData(buffer);
                        var hammerPrice = data.getLong(R_HAMMER_PRICE, 0L);
                        promise.complete(hammerPrice);
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> buyBoost(Profile profile) {
        log.info("Buy boost for profile: {}", profile.getId());
        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            payload.put(R_BOOST_TYPE, "HAMMER");
            //
            var headers = CyberFinanceUtil.getHeaders(profile, payload);
            //
            WebUtil.post(vertx, HOST + "/mining/boost/apply", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Buy boost successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(err -> {
                        var res = new BaseResponse(err.getMessage());
                        if (StatusCode.BAD_REQUEST.equals(res.getStatusCode())) {
                            log.warn("Boost already bought or can not buy: {}", profile);
                            promise.complete();
                        } else if (StatusCode.INTERNAL_SERVER_ERROR.equals(res.getStatusCode())) {
                            log.warn("Boost can not buy: {}", profile);
                            promise.complete();
                        } else {
                            log.error("Buy boost failed: ", err);
                            promise.fail(err);
                        }
                    });
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private void save(Profile profile) {
        PROFILES.put(profile.getId(), profile);
        log.debug("Saved profile: {}", profile);
    }

}
