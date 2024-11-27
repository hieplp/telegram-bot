package dev.hieplp.telegram.bot.yescoin.service.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.common.util.TelegramUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.yescoin.common.model.Config;
import dev.hieplp.telegram.bot.yescoin.common.model.OfflineInfo;
import dev.hieplp.telegram.bot.yescoin.common.model.Profile;
import dev.hieplp.telegram.bot.yescoin.common.util.HeaderUtil;
import dev.hieplp.telegram.bot.yescoin.common.util.RequestUtil;
import dev.hieplp.telegram.bot.yescoin.service.GameService;
import dev.hieplp.telegram.bot.yescoin.service.ProfileService;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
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

    private static final String R_INIT_DATA = "init_data";
    private static final String R_INVITE_CODE = "invite_code";
    private static final String R_ACCESS_TOKEN = "access_token";
    private static final String R_DAILY = "daily";
    private static final String R_NEXT_CHECK_TS = "next_check_ts";
    private static final String R_FARMING = "farming";
    private static final String R_END_AT = "end_at";
    private static final String R_GAME_ID = "game_id";
    private static final String R_PLAY_PASSES = "play_passes";
    private static final String R_POINTS = "points";
    private static final String R_STATUS = "status";

    //
    private static final String DEFAULT_INVITE_CODE = "00001GvF";
    private static final String DEFAULT_GAME_ID = "fa873d13-d831-4d6f-8aee-9cff7a1d0db1";
    private static final String DEFAULT_FARMING_GAME_ID = "53b22103-c7ff-413d-bc63-20f6fb806a07";
    private static final String DEFAULT_PLAY_GAME_ID = "59bcd12e-04e2-404c-a172-311a0084587d";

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
                        var data = RequestUtil.toData(buffer);

                        // Offline info
                        var offlineInfo = new OfflineInfo();
//                        offlineInfo.setDaily(data.getInteger(R_DAILY));
//                        offlineInfo.setNextCheckTs(data.getLong(R_NEXT_CHECK_TS));
//                        offlineInfo.setFarming(data.getInteger(R_FARMING));
//                        offlineInfo.setEndAt(data.getLong(R_END_AT));
//                        offlineInfo.setGameId(data.getString(R_GAME_ID));
//                        offlineInfo.setPlayPasses(data.getInteger(R_PLAY_PASSES));
//                        offlineInfo.setPoints(data.getInteger(R_POINTS));
//                        offlineInfo.setStatus(data.getString(R_STATUS));

                        promise.complete(offlineInfo);
                    })
                    .onFailure(promise::fail);
        });
    }

}
