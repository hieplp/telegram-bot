package dev.hieplp.telegram.bot.mq.service.impl;

import dev.hieplp.telegram.bot.common.exception.NotFoundException;
import dev.hieplp.telegram.bot.common.util.TelegramUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.mq.config.Profile;
import dev.hieplp.telegram.bot.mq.service.MqService;
import io.vertx.core.Future;
import io.vertx.core.MultiMap;
import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;

import java.time.Duration;
import java.util.List;

import static dev.hieplp.telegram.bot.mq.verticle.MqVerticle.PROFILES;

@Slf4j
public class MqServiceImpl implements MqService {

    private static final String HOST = "https://tgapp-api.matchain.io/api/tgapp/v1";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private static final String R_ID = "id";
    private static final String R_UID = "uid";
    private static final String R_FIRST_NAME = "first_name";
    private static final String R_LAST_NAME = "last_name";
    private static final String R_USERNAME = "username";
    private static final String R_TG_LOGIN_PARAMS = "tg_login_params";
    private static final String R_NEXT_CLAIM_TIMESTAMP = "next_claim_timestamp";
    private static final String R_DATA = "data";
    private static final String R_TOKEN = "token";
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private final Vertx vertx;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public MqServiceImpl(Vertx vertx) {
        this.vertx = vertx;
    }

    @Override
    public void register(List<Profile> profiles) {
        log.info("Register profiles: {}", profiles.size());
        log.debug("Register profiles: {}", profiles);
        profiles.forEach(profile -> {
            final var userData = TelegramUtil.parseQueryId(profile.getQueryId());
            if (ObjectUtils.isEmpty(userData)) {
                log.error("Invalid query id: {}", profile.getQueryId());
                return;
            }

            final var user = new JsonObject(userData);
            profile
                    .setUid(user.getLong(R_ID))
                    .setFirstName(user.getString(R_FIRST_NAME))
                    .setLastName(user.getString(R_LAST_NAME))
                    .setUsername(user.getString(R_USERNAME));

            PROFILES.put(profile.getId(), profile);
        });
        log.debug("Registered profiles: {}", PROFILES);
    }

    @Override
    public void claim(String id) {
        log.info("Claim profile: {}", id);
        login(id)
                .onSuccess((loginRes) -> {
                    log.debug("Login successfully with profile: {}", loginRes);
                    getReward(id)
                            .onSuccess((rewardRes) -> {
                                log.debug("Get reward successfully with profile: {}", rewardRes);
                                claimReward(id)
                                        .onSuccess((claimRes) -> {
                                            log.debug("Claim reward successfully with profile: {}", claimRes);
                                            startFarming(id)
                                                    .onSuccess((farmingRes) -> log.debug("Start farming successfully with profile: {}", farmingRes))
                                                    .onFailure(err -> log.error("Failed to start farming: ", err));
                                        })
                                        .onFailure(err -> log.error("Failed to claim reward: ", err));
                            })
                            .onFailure(err -> log.error("Failed to get reward: ", err));
                })
                .onFailure(err -> log.error("Unknown error while claiming: ", err));
    }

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

            final var headers = getHeaders();

            WebUtil.post(HOST + "/user/login", profile, headers, req)
                    .onSuccess(buffer -> {
                        log.debug("Login response: {}", buffer);

                        final var data = getData(buffer);

                        // By default, token lasts for 7 days. But we should refresh it every 3 days for safety
                        profile
                                .setAccessToken(data.getString(R_TOKEN, null))
                                .setAccessExpiredAt(System.currentTimeMillis() + Duration.ofDays(3).toMillis());

                        // Save profile
                        saveProfile(id, profile);

                        promise.complete(profile);
                    }).onFailure(err -> {
                        log.error("Failed to login: ", err);
                        promise.fail(err);
                    });
        });
    }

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
            var req = getAuthReq(profile);
            WebUtil.post(HOST + "/point/reward", profile, getHeaders(profile, req), req)
                    .onSuccess(buffer -> {
                        log.debug("Get reward response: {}", buffer);

                        final var data = getData(buffer);

                        var nextClaimedAt = getNextClaimedAt(data);
                        profile.setNextClaimedAt(nextClaimedAt);

                        // Save profile
                        saveProfile(id, profile);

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
            final var req = getAuthReq(profile);
            final var headers = getHeaders(profile, req);
            WebUtil.post(HOST + "/point/reward/farming", profile, headers, req)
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
            final var req = getAuthReq(profile);
            final var headers = getHeaders(profile, req);
            WebUtil.post(HOST + "/point/reward/farming", profile, headers, req)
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
    private Profile getProfile(String id) {
        if (!PROFILES.containsKey(id)) {
            throw new NotFoundException(id);
        }
        final var profile = PROFILES.get(id);
        log.debug("Found profile: {}", profile);
        return profile;
    }

    private void saveProfile(String id, Profile profile) {
        PROFILES.put(id, profile);
        log.debug("Saved profile: {}", profile);
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private MultiMap getHeaders() {
        final var headers = MultiMap.caseInsensitiveMultiMap();
        headers.add("host", "tgapp-api.matchain.io");
        headers.add("connection", "keep-alive");
        headers.add("accept", "application/json, text/plain, */*");
        headers.add("user-agent", "Mozilla/5.0 (Linux; Android 10; Redmi 4A / 5A Build/QQ3A.200805.001; wv) AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0 Chrome/86.0.4240.185 Mobile Safari/537.36");
        headers.add("content-type", "application/json");
        headers.add("origin", "https://tgapp.matchain.io");
        headers.add("x-requested-with", "tw.nekomimi.nekogram");
        headers.add("sec-fetch-site", "same-site");
        headers.add("sec-fetch-mode", "cors");
        headers.add("sec-fetch-dest", "empty");
        headers.add("referer", "https://tgapp.matchain.io/");
        headers.add("accept-language", "en,en-US;q=0.9");
        return headers;
    }

    private MultiMap getHeaders(JsonObject req) {
        var headers = getHeaders();
        headers.add("Content-Length", String.valueOf(req.toBuffer().length()));
        return headers;
    }

    private MultiMap getHeaders(Profile profile, JsonObject req) {
        var headers = getHeaders(req);
        headers.add("authorization", profile.getAccessToken());
        return headers;
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private Long getNextClaimedAt(JsonObject data) {
        return data.getLong(R_NEXT_CLAIM_TIMESTAMP, 0L);
    }

    private JsonObject getData(JsonObject res) {
        return res.getJsonObject(R_DATA, new JsonObject());
    }

    private JsonObject getData(Buffer res) {
        return getData(new JsonObject(res));
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private JsonObject getAuthReq(Profile profile) {
        var req = new JsonObject();
        req.put(R_UID, profile.getUid());
        return req;
    }
}
