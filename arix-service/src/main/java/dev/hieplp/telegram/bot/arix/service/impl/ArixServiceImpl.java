package dev.hieplp.telegram.bot.arix.service.impl;

import dev.hieplp.telegram.bot.arix.config.Profile;
import dev.hieplp.telegram.bot.arix.service.ArixService;
import dev.hieplp.telegram.bot.common.exception.NotFoundException;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import io.vertx.core.Future;
import io.vertx.core.MultiMap;
import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.List;

import static dev.hieplp.telegram.bot.arix.verticle.ArixVerticle.PROFILES;


@Slf4j
public class ArixServiceImpl implements ArixService {

    private static final String HOST = "https://miner-webapp-pi.vercel.app/api";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private static final String R_LAST_CLAIM = "last_claim";

    private static final String R_ID = "id";

    private static final String R_FIRST_NAME = "first_name";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private final Vertx vertx;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public ArixServiceImpl(Vertx vertx) {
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
        getUserInfo(id)
                .onSuccess(profile -> {
                    log.debug("Get user information successfully: {}", profile);
                    claimFarming(id)
                            .onSuccess(claimRes -> log.debug("Claim farming successfully: {}", claimRes))
                            .onFailure(throwable -> log.error("Error while claiming farming", throwable));
                })
                .onFailure(throwable -> log.error("Error while claiming farming", throwable));
    }

    @Override
    public Future<Profile> getUserInfo(String id) {
        log.info("Get user information for profile: {}", id);

        final var profile = getProfile(id);

        // Check if it is necessary to get user information. Avoid spamming
        if (profile.canNotClaim()) {
            log.info("Can not get user information for profile: {}. Because it is not time to claim", id);
            log.debug("Current time: {}, Next claimed at: {}", System.currentTimeMillis(), profile.getNextClaimedAt());
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            var headers = getHeaders();
            WebUtil.get(vertx, HOST + "/user?id=" + profile.getQueryId(), profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get user information successfully: {}", buffer);

                        final var body = getBody(buffer);

                        final var nextClaimedAt = getNextClaimedAt(body);
                        profile.setNextClaimedAt(nextClaimedAt);

                        final var firstName = getFirstName(body);
                        profile.setFirstName(firstName);

                        final var claimId = getId(body);
                        profile.setId(claimId);

                        saveProfile(id, profile);

                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Error while getting user information", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    @Override
    public Future<Profile> claimFarming(String id) {
        log.info("Claim farming for profile: {}", id);
        final var profile = getProfile(id);

        if (profile.canNotClaim()) {
            log.info("Can not claim farming for profile: {}. Because it is not time to claim", id);
            log.debug("Current time: {}, Next claimed at: {}", System.currentTimeMillis(), profile.getNextClaimedAt());
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            WebUtil.post(vertx, HOST + "/claim?id=" + profile.getQueryId(), profile, getHeaders(), Buffer.buffer(""))
                    .onSuccess(buffer -> {
                        log.debug("Claim farming successfully: {}", buffer);

                        final var body = getBody(buffer);

                        final var nextClaimedAt = getNextClaimedAt(body);
                        profile.setNextClaimedAt(nextClaimedAt);

                        saveProfile(id, profile);

                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Error while claiming farming", throwable);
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
        headers.add("Accept", "application/json, text/plain, */*");
        headers.add("Accept-Language", "en-US,en;q=0.9");
        headers.add("Priority", "u=1, i");
        headers.add("Referer", "https://miner-webapp-pi.vercel.app/");
        headers.add("Sec-Ch-Ua", "\"Microsoft Edge\";v=\"125\", \"Chromium\";v=\"125\", \"Not.A/Brand\";v=\"24\", \"Microsoft Edge WebView2\";v=\"125\"");
        headers.add("Sec-Ch-Ua-Mobile", "?0");
        headers.add("Sec-Ch-Ua-Platform", "\"Windows\"");
        headers.add("Sec-Fetch-Dest", "empty");
        headers.add("Sec-Fetch-Mode", "cors");
        headers.add("Sec-Fetch-Site", "same-origin");
        headers.add("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/125.0.0.0 Safari/537.36 Edg/125.0.0.0");
        return headers;
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private JsonObject getBody(Buffer buffer) {
        return new JsonObject(buffer);
    }

    private Long getNextClaimedAt(JsonObject body) {
        var lastClaim = body.getLong(R_LAST_CLAIM, 0L);
        // By default, the next claim is 6 hours after the last claim
        // But we add 5 hours to make sure there is no error
        return Duration.ofSeconds(lastClaim).toMillis() + Duration.ofHours(5).toMillis();
    }

    private String getId(JsonObject body) {
        return body.getString(R_ID);
    }

    private String getFirstName(JsonObject body) {
        return body.getString(R_FIRST_NAME);
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

}
