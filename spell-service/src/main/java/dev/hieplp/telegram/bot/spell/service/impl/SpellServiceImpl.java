package dev.hieplp.telegram.bot.spell.service.impl;

import dev.hieplp.telegram.bot.common.exception.NotFoundException;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.spell.config.Profile;
import dev.hieplp.telegram.bot.spell.service.SpellService;
import io.vertx.core.Future;
import io.vertx.core.MultiMap;
import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;

import java.time.Duration;
import java.util.List;

import static dev.hieplp.telegram.bot.spell.verticle.SpellVerticle.PROFILES;


@Slf4j
public class SpellServiceImpl implements SpellService {

    private static final String HOST = "https://wallet-api.spell.club";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~


    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~


    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private final Vertx vertx;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public SpellServiceImpl(Vertx vertx) {
        this.vertx = vertx;
    }

    @Override
    public void register(List<Profile> profiles) {
        log.info("Register profiles: {}", profiles.size());
        log.debug("Register profiles: {}", profiles);
        profiles.forEach(profile -> {
            log.debug("Register profile: {}", profile);

            if (ObjectUtils.isEmpty(profile.getQueryId())) {
                return;
            }

            PROFILES.put(profile.getId(), profile);
        });
        log.debug("Registered profiles: {}", PROFILES);
    }

    @Override
    public void claim(String id) {
        log.info("Claim profile: {}", id);
        getUserInfo(id)
                .onSuccess(profile -> {
                    log.debug("Claimed profile: {}", profile);
                })
                .onFailure(throwable -> {
                    log.error("Claim profile failed", throwable);
                });
    }

    @Override
    public Future<Profile> getUserInfo(String id) {
        log.info("Get user info for profile: {}", id);
        final var profile = getProfile(id);
        return Future.future(promise -> {
            final var req = "";
            final var headers = getHeaders(profile);
            WebUtil.post(vertx, HOST + "/user", profile, headers, Buffer.buffer(req))
                    .onSuccess(response -> {
                        final var body = getBody(response);
                        log.debug("Get user info response: {}", body);
                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Get user info failed", throwable);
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
        return MultiMap.caseInsensitiveMultiMap()
                .add("Accept", "application/json, text/plain, */*")
                .add("Accept-Encoding", "gzip, deflate, br, zstd")
                .add("Accept-Language", "en-US,en;q=0.9")
                .add("Origin", "https://wallet.spell.club")
                .add("Pragma", "no-cache")
                .add("Priority", "u=1, i")
                .add("Referer", "https://wallet.spell.club/")
                .add("Sec-Ch-Ua", "\"Not/A)Brand\";v=\"8\", \"Chromium\";v=\"126\", \"Google Chrome\";v=\"126\"")
                .add("Sec-Ch-Ua-Mobile", "?0")
                .add("Sec-Ch-Ua-Platform", "\"Windows\"")
                .add("Sec-Fetch-Dest", "empty")
                .add("Sec-Fetch-Mode", "cors")
                .add("Sec-Fetch-Site", "same-site")
                .add("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/125.0.0.0 Safari/537.36");
    }

    private MultiMap getHeaders(JsonObject payload) {
        var headers = getHeaders();
        headers.add("content-length", String.valueOf(payload.encode().length()));
        return headers;
    }

    private MultiMap getHeaders(Profile profile) {
        final var headers = getHeaders();
        headers.add("Authorization", "tma " + profile.getQueryId());
        return headers;
    }

    private MultiMap getHeaders(Profile profile, JsonObject payload) {
        final var headers = getHeaders(payload);
        headers.add("Authorization", "tma " + profile.getQueryId());
        return headers;
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private JsonObject getBody(Buffer buffer) {
        return new JsonObject(buffer);
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private void waitSeconds(int seconds) {
        try {
            Thread.sleep(Duration.ofSeconds(seconds).toMillis());
        } catch (InterruptedException e) {
            log.error("Wait failed", e);
        }
    }

}
