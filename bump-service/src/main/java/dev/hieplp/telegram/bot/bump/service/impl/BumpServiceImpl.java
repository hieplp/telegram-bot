package dev.hieplp.telegram.bot.bump.service.impl;

import dev.hieplp.telegram.bot.bump.config.Profile;
import dev.hieplp.telegram.bot.bump.service.BumpService;
import dev.hieplp.telegram.bot.common.exception.NotFoundException;
import dev.hieplp.telegram.bot.common.util.RandomUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import io.vertx.core.Future;
import io.vertx.core.MultiMap;
import io.vertx.core.Promise;
import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;

import java.time.Duration;
import java.util.List;

import static dev.hieplp.telegram.bot.bump.verticle.BumpVerticle.PROFILES;

@Slf4j
public class BumpServiceImpl implements BumpService {

    private static final String HOST = "https://api.mmbump.pro/v1";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private static final String R_HASH = "hash";
    private static final String R_SESSION = "session";
    private static final String R_STATUS = "status";
    private static final String R_MOON_TIME = "moon_time";
    private static final String R_TAP_COUNT = "tapCount";
    private static final String R_DAY_GRANT_FIRST = "day_grant_first";
    private static final String R_DAY_GRANT_DAY = "day_grant_day";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private static final String S_IN_PROGRESS = "inProgress";
    private static final String S_AWAIT = "await";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private static final Integer MIN_TAP_COUNT = 50000;
    private static final Integer MAX_TAP_COUNT = 150000;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private final Vertx vertx;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    public BumpServiceImpl(Vertx vertx) {
        this.vertx = vertx;
    }

    @Override
    public void register(List<Profile> profiles) {
        log.info("Register profiles: {}", profiles.size());
        log.debug("Register profiles: {}", profiles);
        profiles.forEach(profile -> {
            log.debug("Register profile: {}", profile);
            PROFILES.put(profile.getId(), profile);
        });
    }

    @Override
    public void claim(String id) {
        log.info("Claim profile: {}", id);
        login(id)
                .onSuccess(loginRes -> {
                    log.debug("Login successfully with profile: {}", loginRes);
                    getFarming(id)
                            .onSuccess(farmingRes -> {
                                log.debug("Get farming data successfully with profile: {}", farmingRes);
                                handleFarming(id)
                                        .onSuccess(handleRes -> log.debug("Handle farming successfully with profile: {}", handleRes))
                                        .onFailure(throwable -> log.error("Failed to handle farming:", throwable));
                            })
                            .onFailure(throwable -> log.error("Failed to get farming data:", throwable));
                })
                .onFailure(throwable -> log.error("Unknown error while claiming profile:", throwable));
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
            final var req = "telegram_id=" + profile.getQueryId();
            WebUtil.post(vertx, HOST + "/auth", profile, getHeaders(req), Buffer.buffer(req))
                    .onSuccess(buffer -> {
                        log.debug("Login response: {}", buffer);

                        final var body = new JsonObject(buffer);

                        // Save access token
                        var hash = body.getString(R_HASH);
                        log.debug("Login hash: {}", hash);
                        profile.setAccessToken(hash);

                        // Save profile
                        saveProfile(id, profile);

                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Failed to login:", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    @Override
    public Future<Profile> getFarming(String id) {
        log.info("Get farming data for profile: {}", id);
        final var profile = getProfile(id);
        return Future.future(promise -> {
            WebUtil.get(vertx, HOST + "/farming", profile, getHeaders(profile))
                    .onSuccess(buffer -> {
                        log.debug("Farming response: {}", buffer);

                        final var body = new JsonObject(buffer);

                        // Get farming information
                        var session = body.getJsonObject(R_SESSION);
                        log.debug("Farming session: {}", session);

                        var status = session.getString(R_STATUS, S_AWAIT);
                        log.debug("Farming status: {}", status);
                        profile.setFarmStatus(status);

                        var moonTime = session.getLong(R_MOON_TIME, 0L);
                        log.debug("Farming moon time: {}", moonTime);
                        profile.setNextClaimedAt(Duration.ofSeconds(moonTime).toMillis());

                        var nextCheckinAt = getNextCheckinAt(body);
                        profile.setNextCheckinAt(nextCheckinAt);

                        // Save farming data
                        saveProfile(id, profile);

                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Failed to get farming data:", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    @Override
    public Future<Profile> handleFarming(String id) {
        log.info("Handle farming for profile: {}", id);

        final var profile = getProfile(id);

        if (profile.canCheckin()) {
            log.info("Profile: {} can checkin", id);
            log.debug("Current time: {}, Next checkin at: {}", System.currentTimeMillis(), profile.getNextCheckinAt());
            checkIn(id)
                    .onSuccess(checkInRes -> log.debug("Checkin successfully with profile: {}", checkInRes))
                    .onFailure(throwable -> log.error("Failed to checkin:", throwable));
        }

        log.info("Profile: {} farming status: {}", id, profile.getFarmStatus());
        return switch (profile.getFarmStatus()) {
            case S_IN_PROGRESS -> {
                if (profile.canNotClaim()) {
                    log.info("Profile: {} can't claim yet", id);
                    log.debug("Current time: {}, Next claimed at: {}", System.currentTimeMillis(), profile.getNextClaimedAt());
                    yield Future.succeededFuture(profile);
                }

                var promise = Promise.<Profile>promise();
                finishFarming(id)
                        .onSuccess(finishRes -> {
                            log.debug("Finish farming successfully with profile: {}", finishRes);
                            startFarming(id)
                                    .onSuccess(startRes -> {
                                        log.debug("Start farming successfully with profile: {}", startRes);
                                        promise.complete(startRes);
                                    })
                                    .onFailure(throwable -> {
                                        log.error("Failed to start farming:", throwable);
                                        promise.fail(throwable);
                                    });
                        })
                        .onFailure(throwable -> {
                            log.error("Failed to finish farming:", throwable);
                            promise.fail(throwable);
                        });

                yield promise.future();
            }
            case S_AWAIT -> startFarming(id);
            default -> Future.failedFuture("Unknown farming status: " + profile.getFarmStatus());
        };
    }

    @Override
    public Future<Profile> startFarming(String id) {
        log.info("Start farming for profile: {}", id);
        final var profile = getProfile(id);
        return Future.future(promise -> {
            final var req = new JsonObject();
            req.put(R_STATUS, S_IN_PROGRESS);
            WebUtil.post(vertx, HOST + "/farming/start", profile, getHeaders(profile, req), req)
                    .onSuccess(buffer -> {
                        log.debug("Start farming response: {}", buffer);

                        final var body = new JsonObject(buffer);

                        // Get farming status
                        profile.setFarmStatus(S_IN_PROGRESS);

                        // Save farming data
                        saveProfile(id, profile);

                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Failed to start farming:", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    @Override
    public Future<Profile> finishFarming(String id) {
        log.info("Finish farming for profile: {}", id);
        final var profile = getProfile(id);
        return Future.future(promise -> {
            final var req = new JsonObject();
            req.put(R_TAP_COUNT, RandomUtil.randomInt(MIN_TAP_COUNT, MAX_TAP_COUNT));
            WebUtil.post(vertx, HOST + "/farming/finish", profile, getHeaders(profile, req), req)
                    .onSuccess(buffer -> {
                        log.debug("Finish farming response: {}", buffer);

                        // Get farming status
                        profile.setFarmStatus(S_AWAIT);

                        // Save farming data
                        saveProfile(id, profile);

                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Failed to finish farming:", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    @Override
    public Future<Profile> checkIn(String id) {
        log.info("Checkin for profile: {}", id);
        final var profile = getProfile(id);
        return Future.future(promise -> {
            var req = new JsonObject();
            WebUtil.post(vertx, HOST + "/grant-day/claim", profile, getHeaders(profile, req), req)
                    .onSuccess(buffer -> {
                        log.debug("Checkin response: {}", buffer);
                        profile.setNextCheckinAt(System.currentTimeMillis() + Duration.ofDays(1).toMillis());
                        saveProfile(id, profile);
                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Failed to checkin:", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private MultiMap getHeaders() {
        final var headers = MultiMap.caseInsensitiveMultiMap();
        headers.add("Accept", "application/json, text/plain, */*");
//        headers.add("Accept-Encoding", "gzip, deflate, br, zstd");
        headers.add("Accept-Language", "vi-VN,vi;q=0.9,fr-FR;q=0.8,fr;q=0.7,en-US;q=0.6,en;q=0.5");
        headers.add("Content-type", "application/x-www-form-urlencoded");
        headers.add("Origin", "https://mmbump.pro");
        headers.add("Referer", "https://mmbump.pro/");
        headers.add("Sec-Ch-Ua", "\"Chromium\";v=\"124\", \"Google Chrome\";v=\"124\", \"Not-A.Brand\";v=\"99\"");
        headers.add("Sec-Ch-Ua-Mobile", "?1");
        headers.add("Sec-Ch-Ua-Platform", "\"Android\"");
        headers.add("Sec-Fetch-Dest", "empty");
        headers.add("Sec-Fetch-Mode", "cors");
        headers.add("Sec-Fetch-Site", "same-site");
        headers.add("User-Agent", "Mozilla/5.0 (Linux; Android 11; SM-A515F) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/88.0.4324.181 Mobile Safari/537.36");
        return headers;
    }

    private MultiMap getHeaders(String req) {
        final var headers = getHeaders();
        headers.add("content-length", String.valueOf(req.length()));
        return headers;
    }

    private MultiMap getHeaders(Profile profile) {
        final var headers = getHeaders();
        headers.add("Authorization", profile.getAccessToken());
        return headers;
    }

    private MultiMap getHeaders(Profile profile, JsonObject req) {
        final var headers = getHeaders(profile);
        headers.add("content-length", String.valueOf(req.toString().length()));
        return headers;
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
        log.debug("Save profile: {}", profile);
        PROFILES.put(id, profile);
        log.debug("Saved profile: {}", profile);
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private Long getNextCheckinAt(JsonObject body) {
        var dayGrantDay = ObjectUtils.defaultIfNull(body.getInteger(R_DAY_GRANT_DAY, 0), 0);
        log.debug("Farming day grant day: {}", dayGrantDay);

        var dayGrantFirst = ObjectUtils.defaultIfNull(body.getLong(R_DAY_GRANT_FIRST, 0L), 0L);
        log.debug("Farming day grant first: {}", dayGrantFirst);
        return Duration.ofSeconds(dayGrantFirst)
                .plus(Duration.ofDays(dayGrantDay + 1))
                .toMillis();
    }
}
