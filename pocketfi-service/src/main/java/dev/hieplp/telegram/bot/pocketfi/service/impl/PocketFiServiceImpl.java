package dev.hieplp.telegram.bot.pocketfi.service.impl;

import dev.hieplp.telegram.bot.common.constants.StatusCode;
import dev.hieplp.telegram.bot.common.exception.NotFoundException;
import dev.hieplp.telegram.bot.common.model.BaseResponse;
import dev.hieplp.telegram.bot.common.service.ConfigService;
import dev.hieplp.telegram.bot.common.service.impl.ConfigServiceImpl;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.pocketfi.config.Profile;
import dev.hieplp.telegram.bot.pocketfi.service.PocketFiService;
import io.vertx.core.Future;
import io.vertx.core.MultiMap;
import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;

import static dev.hieplp.telegram.bot.pocketfi.verticle.PocketFiVerticle.PROFILES;


@Slf4j
public class PocketFiServiceImpl implements PocketFiService {

    private static final String HOST = "https://gm.pocketfi.org/mining";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private static final String R_HEADER_TELEGRAM_RAW_DATA = "telegramRawData";
    private static final String R_USER_MINING = "userMining";
    private static final String R_DTTM_CLAIM_DEADLINE = "dttmClaimDeadline";
    private static final String R_UPDATED_FOR_DAY = "updatedForDay";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private final Vertx vertx;

    private final ConfigService configService = new ConfigServiceImpl();

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public PocketFiServiceImpl(Vertx vertx) {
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
                    save(profile);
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
        getMining(id)
                .onSuccess(profile -> {
                    log.debug("Get mining info successfully: {}", profile);
                    claimMining(id)
                            .onSuccess(claimRes -> log.debug("Complete claim mining successfully: {}", claimRes))
                            .onFailure(throwable -> log.error("Error while claiming mining", throwable));

                    claimDaily(id)
                            .onSuccess(claimRes -> log.debug("Complete claim daily successfully: {}", claimRes))
                            .onFailure(throwable -> log.error("Error while claiming daily", throwable));
                })
                .onFailure(throwable -> log.error("Error while claiming mining", throwable));
    }

    @Override
    public Future<Profile> getMining(String id) {
        log.info("Get mining for profile: {}", id);

        final var profile = getProfile(id);

        // Avoid spamming the server
        if (profile.canNotClaim()) {
            log.info("Can not get mining for profile: {}. Because it is not time to claim", id);
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            WebUtil.get(vertx, HOST + "/getUserMining", profile, getHeaders(profile))
                    .onSuccess(buffer -> {
                        log.debug("Get mining successfully: {}", buffer);

                        final var body = getBody(buffer);
                        final var userMining = getUserMiningBody(body);

                        final var nextClaimedAt = getNextClaimedAt(userMining);
                        profile.setNextClaimedAt(nextClaimedAt);

                        save(profile);

                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Error while getting mining", throwable);

                        var resp = new BaseResponse(throwable.getMessage());
                        if (StatusCode.FORBIDDEN.equals(resp.getStatusCode())) {
                            PROFILES.remove(id);
                            log.warn("Remove profile: {} because of forbidden", id);
                        }

                        promise.fail(throwable);
                    });
        });
    }

    @Override
    public Future<Profile> claimMining(String id) {
        log.info("Claim mining for profile: {}", id);

        final var profile = getProfile(id);

        if (profile.canNotClaim()) {
            log.info("Can not claim mining for profile: {}. Because it is not time to claim", id);
            log.debug("Current time: {}, Next claimed at: {}", System.currentTimeMillis(), profile.getNextClaimedAt());
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            WebUtil.post(vertx, HOST + "/claimMining", profile, getHeaders(profile), Buffer.buffer())
                    .onSuccess(buffer -> {
                        log.debug("Claim mining successfully: {}", buffer);

                        final var body = getBody(buffer);
                        final var nextClaimedAt = getNextClaimedAt(body);
                        profile.setNextClaimedAt(nextClaimedAt);

                        save(profile);

                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Error while claiming mining", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    @Override
    public Future<Void> claimDaily(String id) {
        log.info("Claim daily for  profiles");

        var profile = getProfile(id);

        if (profile.canNotClaimDaily()) {
            log.info("Can not claim daily for profile: {}. Because it is not time to claim", id);
            return Future.succeededFuture();
        }

        return Future.future(promise -> {
            WebUtil.post(vertx, "https://bot2.pocketfi.org/boost/activateDailyBoost", profile, getHeaders(profile), Buffer.buffer())
                    .onSuccess(buffer -> {
                        log.debug("Claim daily successfully: {}", buffer);

                        final var body = getBody(buffer);
                        if (body.containsKey(R_UPDATED_FOR_DAY)) {
                            profile.setNextDailyClaimedAt(System.currentTimeMillis() + Duration.ofDays(1).toMillis());
                        } else {
                            log.error("Error while claiming daily: {}", body);
                        }

                        save(profile);
                    })
                    .onFailure(throwable -> log.error("Error while claiming daily", throwable));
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

    private void save(Profile profile) {
        PROFILES.put(profile.getId(), profile);
        log.debug("Saved profile: {}", profile);
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private MultiMap getHeaders() {
        final var headers = MultiMap.caseInsensitiveMultiMap();
        headers.add("Accept", "*/*");
        headers.add("Accept-Language", "en-US,en;q=0.9");
        headers.add("Connection", "keep-alive");
        headers.add("Host", "gm.pocketfi.org");
        headers.add("Origin", "https://pocketfi.app");
        headers.add("Referer", "https://pocketfi.app/");
        headers.add("Sec-Fetch-Dest", "empty");
        headers.add("Sec-Fetch-Mode", "cors");
        headers.add("Sec-Fetch-Site", "cross-site");
        headers.add("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/125.0.0.0 Safari/537.36 Edg/125.0.0.0");
        headers.add("sec-ch-ua", "\"Microsoft Edge\";v=\"125\", \"Chromium\";v=\"125\", \"Not.A/Brand\";v=\"24\", \"Microsoft Edge WebView2\";v=\"125\"");
        headers.add("sec-ch-ua-mobile", "?0");
        headers.add("sec-ch-ua-platform", "\"Windows\"");
        return headers;
    }

    private MultiMap getHeaders(Profile profile) {
        final var headers = getHeaders();
        headers.add(R_HEADER_TELEGRAM_RAW_DATA, profile.getQueryId());
        return headers;
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private JsonObject getBody(Buffer buffer) {
        return new JsonObject(buffer);
    }

    private JsonObject getUserMiningBody(JsonObject body) {
        return body.getJsonObject(R_USER_MINING);
    }

    private Long getNextClaimedAt(JsonObject body) {
        var claimedAt = body.getLong(R_DTTM_CLAIM_DEADLINE, 0L);
        // Should claim 60 minutes before the deadline
        return claimedAt - Duration.ofMinutes(60).toMillis();
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

}
