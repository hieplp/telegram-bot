package dev.hieplp.telegram.bot.mq.service.impl;

import dev.hieplp.telegram.bot.common.constants.StatusCode;
import dev.hieplp.telegram.bot.common.exception.NotFoundException;
import dev.hieplp.telegram.bot.common.service.ConfigService;
import dev.hieplp.telegram.bot.common.service.impl.ConfigServiceImpl;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.mq.config.Game;
import dev.hieplp.telegram.bot.mq.config.Profile;
import dev.hieplp.telegram.bot.mq.service.MqService;
import dev.hieplp.telegram.bot.mq.util.MqUtil;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.time.Duration;

import static dev.hieplp.telegram.bot.mq.verticle.MqVerticle.PROFILES;

@Slf4j
public class MqServiceImpl implements MqService {

    private static final String HOST = "https://tgapp-api.matchain.io/api/tgapp/v1";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private static final String R_UID = "uid";
    private static final String R_FIRST_NAME = "first_name";
    private static final String R_LAST_NAME = "last_name";
    private static final String R_TG_LOGIN_PARAMS = "tg_login_params";
    private static final String R_NEXT_CLAIM_TIMESTAMP = "next_claim_timestamp";
    private static final String R_TOKEN = "token";
    private static final String R_GAME_ID = "game_id";
    private static final String R_GAME_COUNT = "game_count";
    private static final String R_POINT = "point";
    private static final String R_CODE = "code";
    private static final String R_TYPE = "type";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private final Vertx vertx;

    private final ConfigService configService = new ConfigServiceImpl();

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public MqServiceImpl(Vertx vertx) {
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
                    profile.initTelegramUser();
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
    public void claim(String id) {
        log.info("Claim profile: {}", id);

        //
        var profile = Future.await(this.login(id));
        log.debug("Login successfully with profile: {}", profile);

        //
        var reward = Future.await(this.getReward(id));
        log.debug("Get reward successfully with profile: {}", reward);

        //
        this.claimReward(id)
                .onSuccess((claimRes) -> {
                    log.debug("Claim reward successfully with profile: {}", claimRes);
                    Future.await(this.startFarming(id)
                            .onSuccess((farmingRes) -> log.debug("Start farming successfully with profile: {}", farmingRes))
                            .onFailure(err -> log.error("Failed to start farming: ", err)));

                    this.claimBooster(profile, "daily");
                })
                .onFailure(err -> log.error("Failed to claim reward: ", err));
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    @Override
    public Future<Profile> login(String id) {
        log.info("Login profile: {}", id);

        final var profile = getProfile(id);

        if (profile.isAccessTokenValid()) {
            log.info("Access token is still valid for profile: {}", id);
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {

            final var req = new JsonObject();
            req.put(R_UID, profile.getUid());
            req.put(R_FIRST_NAME, profile.getFirstName());
            req.put(R_LAST_NAME, profile.getLastName());
            req.put(R_TG_LOGIN_PARAMS, profile.getQueryId());

            final var headers = MqUtil.getHeaders();

            WebUtil.post(vertx, HOST + "/user/login", profile, headers, req)
                    .onSuccess(buffer -> {
                        log.debug("Login response: {}", buffer);

                        var raw = buffer.toJsonObject();
                        var status = raw.getInteger(R_CODE, 0);
                        if (StatusCode.UNAUTHORIZED.equals(status)) {
                            log.warn("Removing profile: {} because of unauthorized", id);
                            PROFILES.remove(id);
                            promise.fail("Unauthorized");
                            return;
                        }

                        // By default, token lasts for 7 days. But we should refresh it every 3 days for safety
                        final var data = MqUtil.toData(buffer);
                        profile
                                .setAccessToken(data.getString(R_TOKEN, null))
                                .setAccessExpiredAt(System.currentTimeMillis() + Duration.ofDays(3).toMillis());

                        // Save profile
                        this.save(profile);

                        promise.complete(profile);
                    }).onFailure(err -> {
                        log.error("Failed to login: ", err);
                        promise.fail(err);
                    });
        });
    }

    @Override
    public Future<Void> getProfile(Profile profile) {
        log.info("Get profile: {}", profile.getId());
        return Future.future(promise -> {
            var payload = MqUtil.getAuthReq(profile);
            var headers = MqUtil.getHeaders(profile, payload);
            WebUtil.post(vertx, HOST + "/user/profile", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Get profile response: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> getBalance(Profile profile) {
        log.info("Get balance with profile: {}", profile.getId());
        return Future.future(promise -> {
            var payload = MqUtil.getAuthReq(profile);
            var headers = MqUtil.getHeaders(profile, payload);
            WebUtil.post(vertx, HOST + "/point/balance", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Get balance response: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    @Override
    public Future<Profile> getReward(String id) {
        log.info("Get reward for profile: {}", id);

        final var profile = getProfile(id);

        if (profile.canNotClaim()) {
            log.debug("Get reward for profile: {} failed. Because it's not time yet", id);
            log.debug("Current time: {}, next claim time: {}", System.currentTimeMillis(), profile.getNextClaimedAt());
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            var req = MqUtil.getAuthReq(profile);
            WebUtil.post(vertx, HOST + "/point/reward", profile, MqUtil.getHeaders(profile, req), req)
                    .onSuccess(buffer -> {
                        log.debug("Get reward response: {}", buffer);

                        final var data = MqUtil.toData(buffer);

                        var nextClaimedAt = data.getLong(R_NEXT_CLAIM_TIMESTAMP, 0L);
                        profile.setNextClaimedAt(nextClaimedAt);

                        // Save profile
                        this.save(profile);

                        promise.complete(profile);
                    })
                    .onFailure(err -> {
                        log.error("Failed to get reward: ", err);
                        promise.fail(err);
                    });
        });
    }

    @Override
    public Future<Profile> claimReward(String id) {
        log.info("Claim reward for profile: {}", id);

        final var profile = getProfile(id);

        if (profile.canNotClaim()) {
            log.debug("Claim reward for profile: {} failed. Because it's not time yet", id);
            log.debug("Current time: {}, next claim time: {}", System.currentTimeMillis(), profile.getNextClaimedAt());
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            final var req = MqUtil.getAuthReq(profile);
            final var headers = MqUtil.getHeaders(profile, req);
            WebUtil.post(vertx, HOST + "/point/reward/claim", profile, headers, req)
                    .onSuccess(buffer -> {
                        log.debug("Claim reward response: {}", buffer);
                        promise.complete(profile);
                    })
                    .onFailure(err -> {
                        log.error("Failed to claim reward: ", err);
                        promise.fail(err);
                    });
        });
    }

    @Override
    public Future<Profile> startFarming(String id) {
        log.info("Start farming for profile: {}", id);

        final var profile = getProfile(id);

        if (profile.canNotClaim()) {
            log.debug("Start farming for profile: {} failed. Because it's not time yet", id);
            log.debug("Current time: {}, next claim time: {}", System.currentTimeMillis(), profile.getNextClaimedAt());
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            final var req = MqUtil.getAuthReq(profile);
            final var headers = MqUtil.getHeaders(profile, req);
            WebUtil.post(vertx, HOST + "/point/reward/farming", profile, headers, req)
                    .onSuccess(buffer -> {
                        log.debug("Start farming response: {}", buffer);
                        promise.complete(profile);
                    })
                    .onFailure(err -> {
                        log.error("Failed to start farming: ", err);
                        promise.fail(err);
                    });
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    @Override
    public void claimGames(String id) {
        log.info("Claim games for profile: {}", id);

        final var profile = Future.await(this.login(id));

        //
        final var gameCount = Future.await(this.getGameRule(profile));

        //
        if (gameCount == 0) {
            log.info("No game to play");
            return;
        }

        //
        this.claimBooster(profile, "game");

        //
        for (var i = 0; i < gameCount; i++) {
            var game = Future.await(this.playGame(profile));
            if (StringUtils.isEmpty(game.getGameId())) {
                log.info("No more game to play");
                continue;
            }

            MqUtil.wait(30);

            Future.await(this.claimGame(profile, game));
        }

    }

    @Override
    public Future<Integer> getGameRule(Profile profile) {
        log.info("Get game rule with profile: {}", profile.getId());
        return Future.future(promise -> {
            var headers = MqUtil.getHeaders(profile);
            WebUtil.get(vertx, HOST + "/game/rule", profile, headers)
                    .onSuccess(buffer -> {
                        log.info("Get game rule response: {}", buffer);
                        var data = MqUtil.toData(buffer);
                        var gameCount = data.getInteger(R_GAME_COUNT, 0);
                        promise.complete(gameCount);
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Game> playGame(Profile profile) {
        return Future.future(promise -> {
            var headers = MqUtil.getHeaders(profile);
            WebUtil.get(vertx, HOST + "/game/play", profile, headers)
                    .onSuccess(buffer -> {
                        log.info("Get games response: {}", buffer);
                        var data = MqUtil.toData(buffer);

                        var gameId = data.getString(R_GAME_ID);
                        var gameCount = data.getInteger(R_GAME_COUNT, 0);
                        var game = Game.builder()
                                .gameId(gameId)
                                .gameCount(gameCount)
                                .build();

                        promise.complete(game);
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> claimGame(Profile profile, Game game) {
        log.info("Claim game for profile: {}", profile.getId());
        return Future.future(promise -> {
            // Random score from 80 to 100
            var point = (int) (Math.random() * 20 + 80);

            //
            var payload = new JsonObject();
            payload.put(R_GAME_ID, game.getGameId());
            payload.put(R_POINT, point);

            //
            var headers = MqUtil.getHeaders(profile, payload);

            //
            WebUtil.post(vertx, HOST + "/game/claim", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.info("Claim game response: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public void claimBooster(Profile profile, String type) {
        try {
            log.info("Claim booster for profile: {} with type: {}", profile.getId(), type);
            //
            var req = new JsonObject();
            req.put(R_UID, profile.getUid());
            req.put(R_TYPE, type);
            //
            var headers = MqUtil.getHeaders(profile, req);
            //
            Future.await(
                    WebUtil.post(vertx, HOST + "/daily/task/purchase", profile, headers, req)
                            .onSuccess(buffer -> log.info("Claim booster response: {}", buffer))
                            .onFailure(err -> log.error("Failed to claim booster: ", err))
            );
        } catch (Exception e) {
            log.error("Failed to claim booster: ", e);
        }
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
    }
}
