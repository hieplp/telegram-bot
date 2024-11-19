package dev.hieplp.telegram.bot.toma.service.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.common.constants.StatusCode;
import dev.hieplp.telegram.bot.common.util.RandomUtil;
import dev.hieplp.telegram.bot.common.util.ThreadUtil;
import dev.hieplp.telegram.bot.common.util.TimeUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.toma.common.model.BalanceInfo;
import dev.hieplp.telegram.bot.toma.common.model.Config;
import dev.hieplp.telegram.bot.toma.common.model.Profile;
import dev.hieplp.telegram.bot.toma.common.util.HeaderUtil;
import dev.hieplp.telegram.bot.toma.common.util.RequestUtil;
import dev.hieplp.telegram.bot.toma.service.GameService;
import dev.hieplp.telegram.bot.toma.service.ProfileService;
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
    private static final String API_URL = "https://api-web.tomarket.ai/tomarket-game/v1";

    //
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
            payload.put(R_INIT_DATA, profile.getQueryId());
            payload.put(R_INVITE_CODE, DEFAULT_INVITE_CODE);

            // Prepare headers
            var headers = HeaderUtil.getHeaders(payload);

            // Prepare URL
            var url = API_URL + "/user/login";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Login successfully: {}", buffer);

                        // Check if login failed
                        var raw = new JsonObject(buffer);
                        if (StatusCode.BAD_REQUEST.equals(raw.getInteger(R_STATUS))) {
                            log.warn("Delete profile: {} due to unauthorized", profile.getId());
                            profileService.delete(profile.getId());
                            return;
                        }

                        //
                        var data = RequestUtil.toData(buffer);
                        profile
                                .setAccessToken(data.getString(R_ACCESS_TOKEN))
                                .setAccessExpiredAt(System.currentTimeMillis() + Duration.ofDays(30).toMillis());

                        // Update profile
                        profileService.save(profile);

                        promise.complete(profile);
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Balance
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public Future<BalanceInfo> getBalance(Profile profile) {
        log.info("Get balance: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = API_URL + "/user/balance";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Get balance successfully: {}", buffer);

                        var data = RequestUtil.toData(buffer);

                        // Daily
                        var nextCheckinAt = 0L;
                        if (data.containsKey(R_DAILY)) {
                            var daily = data.getJsonObject(R_DAILY);
                            nextCheckinAt = TimeUtil.toMillis(daily.getLong(R_NEXT_CHECK_TS, 0L));
                        }

                        // Farming
                        var nextClaimedAt = 0L;
                        var canClaim = true;
                        if (data.containsKey(R_FARMING)) {
                            var farming = data.getJsonObject(R_FARMING);
                            nextClaimedAt = TimeUtil.toMillis(farming.getLong(R_END_AT, 0L));
                            canClaim = false;
                        }

                        // Game
                        var playPasses = data.getInteger(R_PLAY_PASSES, 0);

                        //
                        var balance = BalanceInfo.builder()
                                .nextCheckinAt(nextCheckinAt)
                                .nextClaimedAt(nextClaimedAt)
                                .canClaim(canClaim)
                                .playPasses(playPasses)
                                .build();

                        promise.complete(balance);
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Farming
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void claim(String id) {
        log.info("Claim: {}", id);

        // Login
        var profile = Future.await(this.login(id));

        // Check if profile can claim
        if (profile.canNotClaim()) {
            log.debug("Profile cannot claim: {}. Next: {}", profile.getId(), profile.getNextClaimedAt());
            return;
        }

        // Get farming
        var balance = Future.await(this.getBalance(profile));

        // Check if profile can claim
        if (!balance.isCanClaim() && balance.getNextClaimedAt() > System.currentTimeMillis()) {
            log.debug("Profile cannot claim: {}. Next: {}", profile.getId(), balance.getNextClaimedAt());
            profile.setNextClaimedAt(balance.getNextClaimedAt());
            profileService.save(profile);
            return;
        }

        // Claim farming
        if (balance.isCanClaim()) {
            Future.await(this.claimFarming(profile));
            log.info("Claim farming successfully: {}", profile.getId());
        }

        // Start farming
        Future.await(this.startFarming(profile));
        log.info("Start farming successfully: {}", profile.getId());
    }

    private Future<Void> claimFarming(Profile profile) {
        log.info("Claim farming: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();
            payload.put(R_GAME_ID, DEFAULT_FARMING_GAME_ID);

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = API_URL + "/farm/claim";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Claim farming successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    private Future<Void> startFarming(Profile profile) {
        log.info("Start farming: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();
            payload.put(R_GAME_ID, DEFAULT_FARMING_GAME_ID);

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = API_URL + "/farm/start";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Start farming successfully: {}", buffer);

                        var data = RequestUtil.toData(buffer);
                        var nextClaimedAt = TimeUtil.toMillis(data.getLong(R_END_AT, 0L));

                        // Update profile
                        profile.setNextClaimedAt(nextClaimedAt);
                        profileService.save(profile);

                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Claim tasks
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void claimCheckin(String id) {
        log.info("Claim checkin: {}", id);

        // Login
        var profile = Future.await(this.login(id));

        // Check if profile can claim
        if (profile.canNotClaim()) {
            log.debug("Profile cannot check in: {}. Next: {}", profile.getId(), profile.getNextCheckinAt());
            return;
        }

        // Get balance
        var balance = Future.await(this.getBalance(profile));

        // Check if profile can claim
        if (balance.getNextCheckinAt() > System.currentTimeMillis()) {
            log.debug("Profile cannot check in: {}. Next: {}", profile.getId(), balance.getNextCheckinAt());
            profile.setNextCheckinAt(balance.getNextCheckinAt());
            profileService.save(profile);
            return;
        }

        // Claim checkin
        Future.await(this.claimCheckin(profile));
        log.info("Claim checkin successfully: {}", profile.getId());
    }

    private Future<Void> claimCheckin(Profile profile) {
        log.info("Claim checkin for profile: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();
            payload.put(R_GAME_ID, DEFAULT_GAME_ID);

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = API_URL + "/daily/claim";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Claim checkin successfully: {}", buffer);

                        var data = RequestUtil.toData(buffer);
                        var nextCheckinAt = TimeUtil.toMillis(data.getLong(R_NEXT_CHECK_TS, 0L));

                        // Update profile
                        profile.setNextCheckinAt(nextCheckinAt);
                        profileService.save(profile);

                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Play games
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void claimGames(String id) {
        log.info("Claim games: {}", id);

        // Login
        var profile = Future.await(this.login(id));

        // Balance
        var balance = Future.await(this.getBalance(profile));

        // Check if profile can play
        if (balance.getPlayPasses() <= 0) {
            log.debug("Profile cannot play: {}. Passes: {}", profile.getId(), balance.getPlayPasses());
            return;
        }

        var playPasses = Math.min(balance.getPlayPasses(), config.getGameConfig().getMaxPlayPasses());
        for (int i = 0; i < playPasses; i++) {
            // Play game
            Future.await(this.playGame(profile));

            // Wait 30s
            log.debug("Play game: {}. Wait 30s.", profile.getId());
            ThreadUtil.sleep(30);

            // Claim game
            Future.await(this.claimGame(profile));

            //
            log.debug("Claim game: {}. Wait 30s.", profile.getId());
            ThreadUtil.sleep(30);
        }

        log.info("All games are claimed successfully: {}", profile.getId());
    }

    private Future<Void> playGame(Profile profile) {
        log.info("Play game: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();
            payload.put(R_GAME_ID, DEFAULT_PLAY_GAME_ID);

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = API_URL + "/game/play";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Play game successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    private Future<Void> claimGame(Profile profile) {
        log.info("Claim game: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();
            payload.put(R_GAME_ID, DEFAULT_PLAY_GAME_ID);
            payload.put(R_POINTS, RandomUtil.randomInt(config.getGameConfig().getMinPoints(), config.getGameConfig().getMaxPoints()));

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = API_URL + "/game/claim";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Claim game successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }
}
