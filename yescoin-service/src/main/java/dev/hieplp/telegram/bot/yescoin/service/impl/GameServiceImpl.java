package dev.hieplp.telegram.bot.yescoin.service.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.common.util.RandomUtil;
import dev.hieplp.telegram.bot.common.util.TelegramUtil;
import dev.hieplp.telegram.bot.common.util.ThreadUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.yescoin.common.model.CollectCoinsInfo;
import dev.hieplp.telegram.bot.yescoin.common.model.Config;
import dev.hieplp.telegram.bot.yescoin.common.model.OfflineInfo;
import dev.hieplp.telegram.bot.yescoin.common.model.Profile;
import dev.hieplp.telegram.bot.yescoin.common.util.HeaderUtil;
import dev.hieplp.telegram.bot.yescoin.common.util.RequestUtil;
import dev.hieplp.telegram.bot.yescoin.service.GameService;
import dev.hieplp.telegram.bot.yescoin.service.ProfileService;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;


@Slf4j
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class GameServiceImpl implements GameService {

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Static fields
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    //
    private static final String API_URL = "https://bi.yescoin.gold";

    //
    private static final String CODE = "code";
    private static final String TOKEN = "token";
    private static final String CLAIM_TYPE = "claimType";
    private static final String CREATE_AT = "createAt";
    private static final String DESTINATION = "destination";
    private static final String ID = "id";
    private static final String TRANSACTION_ID = "transactionId";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Private fields
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private final Vertx vertx;

    private final Config config;

    private final ProfileService profileService;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Login
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public Future<Profile> login(String id) {
        log.info("Login: {}", id);

        var profile = profileService.get(id);

        if (profile.isAccessTokenValid()) {
            log.debug("Access token is still valid: {}. Next: {}", profile.getId(), profile.getAccessExpiredAt());
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();
            payload.put(CODE, String.join("&", TelegramUtil.parseQueryIdIntoArray(profile.getQueryId())));

            var t = TelegramUtil.parseQueryIdIntoArray(profile.getQueryId());

            // Prepare headers
            var headers = HeaderUtil.getHeaders(payload);

            // Prepare URL
            var url = API_URL + "/user/login";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Login successfully: {}", buffer);
                        var data = RequestUtil.toData(buffer);

                        // Token
                        var token = data.getString(TOKEN);
                        profile.setAccessToken(token);
                        profile.setAccessExpiredAt(System.currentTimeMillis() + Duration.ofDays(1).toMillis());

                        //
                        profileService.save(profile);

                        promise.complete(profile);
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Claim Offline
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void claimOffline(String id) {
        log.info("Claim offline: {}", id);

        // Login
        var profile = Future.await(this.login(id));

        // Get offline info
        var offlineInfo = Future.await(this.getOfflineInfo(profile));

        // Check bot enabled
        if (!offlineInfo.isBotEnabled()) {
            log.info("Bot is disabled: {}", profile.getId());
            return;
        }

        // Claim offline bonus
        Future.await(this.claimOffline(profile, offlineInfo));
        log.info("Claim offline bonus successfully: {}", profile.getId());
    }

    private Future<OfflineInfo> getOfflineInfo(Profile profile) {
        log.info("Get offline info: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile);

            // Prepare URL
            var url = API_URL + "/game/getOfflineYesPacBonusInfo";

            // Send request
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.trace("Get offline info successfully: {}", buffer);

                        var rawData = new JsonObject(buffer);
                        var data = RequestUtil.toArray(buffer);

                        // Offline info
                        var offlineInfo = new OfflineInfo();

                        //
                        var code = rawData.getInteger(CODE, 0);
                        offlineInfo.setBotEnabled(400027 != code);

                        //
                        var first = data.getJsonObject(0);
                        if (first != null) {
                            log.info("First: {}", first);
                            offlineInfo.setTransactionId(first.getString(TRANSACTION_ID));
                            offlineInfo.setClaimType(first.getInteger(CLAIM_TYPE));
                        }

                        promise.complete(offlineInfo);
                    })
                    .onFailure(promise::fail);
        });
    }

    private Future<Void> claimOffline(Profile profile, OfflineInfo offlineInfo) {
        log.info("Claim offline bonus: {} with {}", profile.getId(), offlineInfo);
        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();
            payload.put(ID, offlineInfo.getTransactionId());
            payload.put(CLAIM_TYPE, offlineInfo.getClaimType());
            payload.put(DESTINATION, "");
            payload.put(CREATE_AT, Duration.ofMillis(System.currentTimeMillis()).toSeconds());

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = API_URL + "/game/claimOfflineYesPacBonus";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Claim offline bonus successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Claim Coins
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void claimCoins(String id) {
        log.info("Claim coins: {}", id);

        // Login
        var profile = Future.await(this.login(id));

        //
        var claimCoinsConfig = config.getClaimCoinsConfig();

        // Collect coins
        while (true) {
            //
            var takenCoins = RandomUtil.randomInt(claimCoinsConfig.getMinCoinsPerClaim(), claimCoinsConfig.getMaxCoinsPerClaim());
            var info = Future.await(this.collectCoins(profile, takenCoins));

            // Out of available coins
            if (400003 == info.getCode()) {
                log.info("Claim coins failed: {}", profile.getId());
                var success = Future.await(this.recoverCoinPool(profile));
                if (!success) {
                    log.warn("Recover coin pool failed: {}", profile.getId());
                    break;
                }
            } else if (info.getCode() != 0) {
                break;
            }
            log.debug("Collected {} coins for {}", takenCoins, profile.getId());

            ThreadUtil.sleep(5);
            log.debug("Sleep 10 seconds");
        }

        log.info("Claim coins successfully: {}", profile.getId());
    }

    private Future<CollectCoinsInfo> collectCoins(Profile profile, int takenCoins) {
        log.info("Collect coins: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = Buffer.buffer(String.valueOf(takenCoins));

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile);

            // Prepare URL
            var url = API_URL + "/game/collectCoin";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Collect coins successfully: {}", buffer);
                        var data = new JsonObject(buffer);
                        var code = data.getInteger(CODE, 0);
                        promise.complete(CollectCoinsInfo.builder()
                                .code(code)
                                .build());
                    })
                    .onFailure(promise::fail);
        });
    }

    private Future<Boolean> recoverCoinPool(Profile profile) {
        log.info("Recover coin pool: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = API_URL + "/game/recoverCoinPool";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Recover coin pool successfully: {}", buffer);
                        var data = new JsonObject(buffer);
                        var code = data.getInteger(CODE, 0);
                        promise.complete(0 == code);
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
}
