package dev.hieplp.telegram.bot.timefarm.service.impl;

import dev.hieplp.telegram.bot.common.exception.NotFoundException;
import dev.hieplp.telegram.bot.common.util.RandomUserAgent;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.timefarm.config.Profile;
import dev.hieplp.telegram.bot.timefarm.service.TimeFarmService;
import io.vertx.core.Future;
import io.vertx.core.MultiMap;
import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static dev.hieplp.telegram.bot.timefarm.verticle.TimeFarmVerticle.PROFILES;


@Slf4j
public class TimeFarmServiceImpl implements TimeFarmService {

    private static final String HOST = "https://tg-bot-tap.laborx.io/api/v1";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private static final String R_TOKEN = "token";
    private static final String R_FARMING_DURATION_IN_SEC = "farmingDurationInSec";
    private static final String R_ACTIVE_FARMING_STARTED_AT = "activeFarmingStartedAt";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private final Vertx vertx;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public TimeFarmServiceImpl(Vertx vertx) {
        this.vertx = vertx;
    }

    @Override
    public void register(List<Profile> profiles) {
        log.info("Register profiles: {}", profiles.size());
        log.debug("Register profiles: {}", profiles);
        profiles.forEach(profile -> PROFILES.put(profile.getId(), profile));
        log.debug("Registered profiles: {}", PROFILES);
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    @Override
    public void claim(String id) {
        log.info("Claim profile: {}", id);
        getToken(id)
                .onSuccess(tokenRes -> {
                    log.debug("Get token successfully: {}", tokenRes);
                    getFarming(id)
                            .onSuccess(farmingRes -> {
                                log.debug("Get farming successfully: {}", farmingRes);

                                if (farmingRes.canNotClaim()) {
                                    log.info("Failed to claim farming for profile: {}. Can not claim", id);
                                    log.debug("Current time: {} , Next claimed at: {}", System.currentTimeMillis(), farmingRes.getNextClaimedAt());
                                    return;
                                }

                                if (farmingRes.getNextClaimedAt().equals(0L)) {
                                    log.debug("Next claimed at is 0. Start farming");
                                    startFarming(id)
                                            .onSuccess(startRes -> log.debug("Start farming successfully: {}", startRes))
                                            .onFailure(throwable -> log.error("Error while starting farming", throwable));
                                } else {
                                    log.debug("Next claimed at is not 0. Claim farming");
                                    claimFarming(id)
                                            .onSuccess(claimRes -> {
                                                log.debug("Claim farming successfully: {}", claimRes);
                                                startFarming(id)
                                                        .onSuccess(startRes -> log.debug("Start farming successfully: {}", startRes))
                                                        .onFailure(throwable -> log.error("Error while starting farming", throwable));
                                            });
                                }
                            })
                            .onFailure(throwable -> log.error("Error while claiming farming", throwable));
                })
                .onFailure(throwable -> log.error("Error while claiming farming", throwable));
    }

    @Override
    public Future<Profile> getFarming(String id) {
        log.info("Get farming for profile: {}", id);
        final var profile = getProfile(id);

        // Avoid getting farming if it can not be claimed
        if (profile.canNotClaim()) {
            log.info("Failed to get farming for profile: {}. Can not claim", id);
            log.debug("Current time: {} , Next claimed at: {}", System.currentTimeMillis(), profile.getNextClaimedAt());
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            var headers = getHeaders(profile);
            WebUtil.get(vertx, HOST + "/farming/info", profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get farming successfully: {}", buffer);
                        final var body = getBody(buffer);
                        profile.setNextClaimedAt(getNextClaimedAt(body, profile.getNextClaimedAt()));
                        saveProfile(id, profile);
                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Error while getting farming", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    @Override
    public Future<Profile> claimFarming(String id) {
        log.info("Claim farming for profile: {}", id);
        final var profile = getProfile(id);
        return Future.future(promise -> {
            var req = new JsonObject();
            var headers = getHeaders(profile, req);
            WebUtil.post(vertx, HOST + "/farming/finish", profile, headers, Buffer.buffer(req.toString()))
                    .onSuccess(buffer -> {
                        log.debug("Claim farming successfully: {}", buffer);
                        profile.setNextClaimedAt(0L);
                        saveProfile(id, profile);
                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Error while claiming farming", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    @Override
    public Future<Profile> startFarming(String id) {
        log.info("Start farming for profile: {}", id);
        final var profile = getProfile(id);
        return Future.future(promise -> {
            var req = new JsonObject();
            var headers = getHeaders(profile, req);
            WebUtil.post(vertx, HOST + "/farming/start", profile, headers, req)
                    .onSuccess(buffer -> {
                        log.debug("Start farming successfully: {}", buffer);
                        final var body = getBody(buffer);
                        profile.setNextClaimedAt(getNextClaimedAt(body, profile.getNextClaimedAt()));
                        saveProfile(id, profile);
                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Error while starting farming", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    @Override
    public Future<Profile> getToken(String id) {
        log.info("Get token for profile: {}", id);

        final var profile = getProfile(id);

        if (profile.isAccessTokenValid()) {
            log.info("Failed to get token for profile: {}. Access token is still valid", id);
            log.debug("Current time: {} , Expired time: {}", System.currentTimeMillis(), profile.getAccessExpiredAt());
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            var req = new JsonObject();
            req.put("initData", profile.getQueryId());
            req.put("platform", "android");

            var headers = getHeaders(req);
            WebUtil.post(vertx, HOST + "/auth/validate-init/v2", profile, headers, req)
                    .onSuccess(buffer -> {
                        log.debug("Get token successfully: {}", buffer);

                        final var body = getBody(buffer);

                        final var token = body.getString(R_TOKEN);
                        profile.setAccessToken(token);

                        // As default, TimeFarm token has lifetime of 24 hours.
                        // But we will set it to 12 hours to avoid any unexpected issues.
                        final var expiredAt = System.currentTimeMillis() + Duration.ofHours(12).toMillis();
                        profile.setAccessExpiredAt(expiredAt);

                        saveProfile(id, profile);

                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Error while getting token", throwable);
                        promise.fail(throwable);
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
        headers.add("Host", "tg-bot-tap.laborx.io");
        headers.add("Connection", "keep-alive");
        headers.add("Content-Type", "application/json");
        headers.add("Accept", "*/*");
        headers.add("Accept-Language", "en,en-US;q=0.9");
        headers.add("Origin", "https://tg-tap-miniapp.laborx.io");
        headers.add("X-Requested-With", "org.telegram.messenger");
        headers.add("Sec-Fetch-Site", "same-site");
        headers.add("Sec-Fetch-Mode", "cors");
        headers.add("Sec-Fetch-Dest", "empty");
        headers.add("Sec-ch-ua", "\"Google Chrome\";v=\"89\", \"Chromium\";v=\"89\", \";Not A Brand\";v=\"99\"");
        headers.add("Sec-ch-ua-mobile", "?0");
        headers.add("Sec-ch-ua-platform", "\"Windows\"");
        headers.add("Referer", "https://tg-tap-miniapp.laborx.io/");
        headers.add("priority", "u=1, i");
        headers.add("User-Agent", RandomUserAgent.getRandomUserAgent());
        return headers;
    }

    private MultiMap getHeaders(Profile profile) {
        var headers = getHeaders();
        headers.add("Authorization", "Bearer " + profile.getAccessToken());
        return headers;
    }

    private MultiMap getHeaders(Profile profile, JsonObject body) {
        var headers = getHeaders(profile);
        headers.set("Content-Length", String.valueOf(body.toString().length()));
        return headers;
    }

    private MultiMap getHeaders(String req) {
        var headers = getHeaders();
        headers.add("Content-Length", String.valueOf(req.length()));
        return headers;
    }

    public MultiMap getHeaders(JsonObject req) {
        return getHeaders(req.toString());
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private JsonObject getBody(Buffer buffer) {
        return new JsonObject(buffer);
    }

    private Long getNextClaimedAt(JsonObject body, Long currentNextClaimedAt) {
        var farmingDurationInSec = body.getLong(R_FARMING_DURATION_IN_SEC);
        var activeFarmingStartedAt = body.getString(R_ACTIVE_FARMING_STARTED_AT);
        if (ObjectUtils.isEmpty(farmingDurationInSec) || ObjectUtils.isEmpty(activeFarmingStartedAt)) {
            return currentNextClaimedAt;
        }
        var milliseconds = Instant.parse(activeFarmingStartedAt).toEpochMilli();
        return milliseconds + Duration.ofSeconds(farmingDurationInSec).toMillis();
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

}
