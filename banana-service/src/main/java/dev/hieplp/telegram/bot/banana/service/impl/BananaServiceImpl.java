package dev.hieplp.telegram.bot.banana.service.impl;

import dev.hieplp.telegram.bot.banana.config.BananaInfo;
import dev.hieplp.telegram.bot.banana.config.LotteryInfo;
import dev.hieplp.telegram.bot.banana.config.Profile;
import dev.hieplp.telegram.bot.banana.config.UserInfo;
import dev.hieplp.telegram.bot.banana.service.BananaService;
import dev.hieplp.telegram.bot.banana.util.BananaUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.List;

import static dev.hieplp.telegram.bot.banana.verticle.BananaVerticle.PROFILES;

@Slf4j
@RequiredArgsConstructor
public class BananaServiceImpl implements BananaService {

    private static final String HOST = "https://interface.carv.io/banana";

    private static final String R_TG_INFO = "tgInfo";
    private static final String R_TOKEN = "token";
    private static final String R_CLICK_COUNT = "clickCount";

    private static final String R_MAX_CLICK_COUNT = "max_click_count";
    private static final String R_TODAY_CLICK_COUNT = "today_click_count";

    private static final String R_DAILY_PEEL_LIMIT = "daily_peel_limit";
    private static final String R_REMAIN_LOTTERY_COUNT = "remain_lottery_count";
    private static final String R_CLAIM_LOTTERY_TYPE = "claimLotteryType";

    private static final String R_LOTTERY_INFO = "lottery_info";
    private static final String R_COUNTDOWN_END = "countdown_end";
    private static final String R_LAST_COUNTDOWN_START_TIME = "last_countdown_start_time";
    private static final String R_BANANA_ID = "bananaId";
    private static final String R_BANANA_ID_V2 = "banana_id";
    private static final String R_BANANA_LIST = "banana_list";
    private static final String R_COUNT = "count";

    private final Vertx vertx;

    @Override
    public void register(List<Profile> profiles) {
        log.info("Register profiles: {}", profiles);
        profiles.forEach(profile -> PROFILES.put(profile.getId(), profile));
        log.debug("Registered profiles: {}", PROFILES);
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void claimClicks(String id) {
        log.info("Claim with id: {}", id);

        // Get profile
        final var profile = Future.await(this.login(id));

        // Check can claim click
        if (profile.canNotClaimClick()) {
            log.warn("Can not claim click: {}", profile);
            return;
        }

        // Get user info
        this.getUserInfo(profile)
                .onSuccess(userInfo -> {
                    log.info("Get user info successfully: {}", userInfo);

                    // Get clicks to claim
                    var clicks = userInfo.getMaxClickCount() - userInfo.getTotalClickCount();

                    // Check there are clicks to claim
                    if (clicks <= 0) {
                        log.warn("No clicks to claim");
                        return;
                    }

                    // Claim clicks
                    this.claimClicks(profile, clicks)
                            .onSuccess(res -> log.info("Claim clicks successfully: {}", clicks))
                            .onFailure(err -> log.error("Claim clicks failed: ", err));
                })
                .onFailure(err -> log.error("Get user info failed: ", err));
    }

    @Override
    public Future<Void> claimClicks(Profile profile, Integer clicks) {
        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            payload.put(R_CLICK_COUNT, clicks);

            //
            var headers = BananaUtil.getHeaders(profile, payload);

            //
            WebUtil.post(vertx, HOST + "/do_click", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Claim clicks successfully: {}", buffer);

                        var profileToSave = PROFILES.get(profile.getId());
                        profileToSave.setNextClickClaimedAt(System.currentTimeMillis() + Duration.ofHours(12).toMillis());
                        this.save(profileToSave);

                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void claimLottery(String id) {
        log.info("Claim lottery with id: {}", id);

        //
        var profile = Future.await(this.login(id));

        // Check can claim lottery
        if (profile.canNotClaimLottery()) {
            log.warn("Can not claim lottery: {}", profile);
            return;
        }

        // Get lottery
        this.getLotteryInfo(profile)
                .onSuccess(lotteryInfos -> {
                    if (lotteryInfos.getStatus()) {
                        Future.await(this.claimLottery(profile));
                        lotteryInfos.setRemaining(lotteryInfos.getRemaining() + 1);
                    }

                    if (lotteryInfos.getRemaining() > 0) {
                        this.doLottery(profile)
                                .onSuccess(res -> log.info("Do lottery successfully"))
                                .onFailure(err -> log.error("Do lottery failed: ", err));
                    }
                })
                .onFailure(err -> log.error("Get lotteries failed: ", err));
    }

    @Override
    public Future<Void> claimLottery(Profile profile) {
        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            payload.put(R_CLAIM_LOTTERY_TYPE, 1);

            //
            var headers = BananaUtil.getHeaders(profile, payload);

            //
            WebUtil.post(vertx, HOST + "/claim_lottery", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Claim lottery successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> doLottery(Profile profile) {
        return Future.future(promise -> {
            var payload = new JsonObject();
            var headers = BananaUtil.getHeaders(profile, payload);
            WebUtil.post(vertx, HOST + "/do_lottery", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Do lottery successfully: {}", buffer);
                        profile.setNextLotteryClaimedAt(System.currentTimeMillis() + Duration.ofHours(1).toMillis());
                        this.save(profile);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<LotteryInfo> getLotteryInfo(Profile profile) {
        log.info("Get lotteries for profile: {}", profile);
        return Future.future(promise -> {
            var headers = BananaUtil.getHeaders(profile);
            WebUtil.get(vertx, HOST + "/get_lottery_info", profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get lotteries successfully: {}", buffer);
                        var data = BananaUtil.toData(buffer);

                        var remaining = data.getInteger(R_REMAIN_LOTTERY_COUNT);
                        var status = data.getBoolean(R_COUNTDOWN_END);

                        var lotteryInfo = LotteryInfo.builder()
                                .remaining(remaining)
                                .status(status)
                                .build();

                        promise.complete(lotteryInfo);
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void swapBanana(String id) {
        log.info("Swap banana with id: {}", id);

        //
        var profile = Future.await(this.login(id));

        // Check can swap banana
        if (profile.canNotSwapBanana()) {
            log.warn("Can not swap banana: {}", profile);
            return;
        }

        // Get banana info
        getBananaInfo(profile)
                .onSuccess(bananaInfo -> {
                    log.info("Get banana info successfully: {}", bananaInfo);
                    // Swap banana
                    this.swapBanana(profile, bananaInfo)
                            .onSuccess(res -> log.info("Swap banana successfully"))
                            .onFailure(err -> log.error("Swap banana failed: ", err));
                })
                .onFailure(err -> log.error("Get banana info failed: ", err));
    }

    @Override
    public Future<BananaInfo> getBananaInfo(Profile profile) {
        log.info("Get banana info for profile: {}", profile);
        return Future.future(promise -> {
            var headers = BananaUtil.getHeaders(profile);
            WebUtil.get(vertx, HOST + "/get_banana_list", profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get banana info successfully: {}", buffer);
                        var data = BananaUtil.toData(buffer);

                        var max = 0;
                        var maxId = 0;

                        var list = data.getJsonArray(R_BANANA_LIST);
                        for (var o : list) {
                            var item = (JsonObject) o;

                            // Don't have this banana kind
                            var count = item.getInteger(R_COUNT);
                            if (count <= 0) {
                                continue;
                            }

                            // Find the banana with the highest daily peel limit
                            var dailyPeelLimit = item.getInteger(R_DAILY_PEEL_LIMIT);
                            if (dailyPeelLimit > max) {
                                max = dailyPeelLimit;
                                maxId = item.getInteger(R_BANANA_ID_V2);
                            }
                        }

                        var bananaInfo = BananaInfo.builder()
                                .id(maxId)
                                .build();

                        promise.complete(bananaInfo);
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> swapBanana(Profile profile, BananaInfo banana) {
        log.info("Swap banana for profile: {} with banana: {}", profile, banana);
        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            payload.put(R_BANANA_ID, banana.getId());

            //
            var headers = BananaUtil.getHeaders(profile, payload);

            //
            WebUtil.post(vertx, HOST + "/do_equip", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Swap banana successfully: {}", buffer);
                        profile.setNextBananaSwappedAt(System.currentTimeMillis() + Duration.ofHours(24).toMillis());
                        this.save(profile);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public Future<Profile> login(String id) {
        log.info("Login with id: {}", id);

        var profile = PROFILES.get(id);

        if (profile.isAccessTokenValid()) {
            log.debug("Profile access token is valid: {}", profile);
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            payload.put(R_TG_INFO, profile.getQueryId());

            //
            var headers = BananaUtil.getHeaders(payload);

            //
            WebUtil.post(vertx, HOST + "/login", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Login successfully: {}", buffer);
                        var data = BananaUtil.toData(buffer);

                        //
                        var token = data.getString(R_TOKEN);
                        profile.setAccessToken(token);
                        profile.setAccessExpiredAt(System.currentTimeMillis() + Duration.ofHours(24).toMillis());

                        //
                        this.save(profile);

                        // Complete promise
                        promise.complete(profile);
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<UserInfo> getUserInfo(Profile profile) {
        log.info("Get user info for profile: {}", profile);
        return Future.future(promise -> {
            var headers = BananaUtil.getHeaders(profile);
            WebUtil.get(vertx, HOST + "/get_user_info", profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get user info successfully: {}", buffer);
                        var data = BananaUtil.toData(buffer);

                        var lotteryInfo = data.getJsonObject(R_LOTTERY_INFO);
                        var countdownEnd = lotteryInfo.getBoolean(R_COUNTDOWN_END);
                        var lastCountdownStartTime = lotteryInfo.getLong(R_LAST_COUNTDOWN_START_TIME);

                        var maxClickCount = data.getInteger(R_MAX_CLICK_COUNT);
                        var todayClickCount = data.getInteger(R_TODAY_CLICK_COUNT);

                        //
                        var userInfo = UserInfo.builder()
                                //
                                .maxClickCount(maxClickCount)
                                .totalClickCount(todayClickCount)
                                //
                                .countdownEnd(countdownEnd)
                                .lastCountdownStartTime(lastCountdownStartTime)
                                //
                                .build();

                        promise.complete(userInfo);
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
