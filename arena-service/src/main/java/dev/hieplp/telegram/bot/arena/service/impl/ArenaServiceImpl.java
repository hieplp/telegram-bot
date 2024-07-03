package dev.hieplp.telegram.bot.arena.service.impl;

import dev.hieplp.telegram.bot.arena.config.Profile;
import dev.hieplp.telegram.bot.arena.service.ArenaService;
import dev.hieplp.telegram.bot.common.exception.NotFoundException;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import io.vertx.core.Future;
import io.vertx.core.MultiMap;
import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

import static dev.hieplp.telegram.bot.arena.verticle.ArenaVerticle.PROFILES;

@Slf4j
public class ArenaServiceImpl implements ArenaService {

    private static final String HOST = "https://bot.arenavs.com/v1";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private static final String R_DATA = "data";
    private static final String R_FARM_START = "farmStart";
    private static final String R_FARM_END = "farmEnd";
    private static final String R_EXP = "exp";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private final Vertx vertx;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public ArenaServiceImpl(Vertx vertx) {
        this.vertx = vertx;
    }

    @Override
    public void register(List<Profile> profiles) {
        log.info("Register profiles: {}", profiles.size());
        log.debug("Register profiles: {}", profiles);
        profiles.forEach(profile -> PROFILES.put(profile.getId(), profile));
        log.debug("Registered profiles: {}", PROFILES);
    }

    @Override
    public void claim(String id) {
        log.info("Claim profile: {}", id);
        getUserInfo(id)
                .onSuccess(userRes -> {
                    log.debug("User info response: {}", userRes);
                    claimFarm(id)
                            .onSuccess(claimRes -> log.debug("Claim farm response: {}", claimRes))
                            .onFailure(throwable -> log.error("Failed to claim farm for profile: {}", id, throwable));
                })
                .onFailure(throwable -> log.error("Failed to claim profile: {}", id, throwable));
    }

    @Override
    public Future<Profile> getUserInfo(String id) {
        log.info("Get userInfo for profile: {}", id);
        final var profile = getProfile(id);
        return Future.future(promise -> {
            var headers = getHeaders(profile);
            WebUtil.get(vertx, HOST + "/profile", profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("UserInfo response: {}", buffer);

                        final var data = getData(buffer);
                        profile.setNextClaimedAt(getNextClaimedAt(data));
                        saveProfile(id, profile);

                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Failed to get userInfo for profile: {}", id, throwable);
                        promise.fail(throwable);
                    });
        });
    }

    @Override
    public Future<Profile> claimFarm(String id) {
        log.info("Claim farm for profile: {}", id);
        final var profile = getProfile(id);
        if (profile.cannotClaim()) {
            log.info("Cannot claim farm for profile: {}. Because it is not ready", id);
            log.debug("Current time: {}, Next claimed at: {}", System.currentTimeMillis(), profile.getNextClaimedAt());
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            var req = "";
            var headers = getHeaders(profile, req);
            WebUtil.post(vertx, HOST + "/profile/farm-coin", profile, headers, Buffer.buffer(req))
                    .onSuccess(buffer -> {
                        log.debug("Claim farm response: {}", buffer);

                        final var data = getData(buffer);

                        final var exp = data.getLong(R_EXP, 0L);
                        profile.setNextClaimedAt(System.currentTimeMillis() + exp);

                        saveProfile(id, profile);

                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Failed to claim farm for profile: {}", id, throwable);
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
        headers.add("Cache-Control", "no-cache");
        headers.add("Origin", "https://bot-coin.arenavs.com");
        headers.add("Pragma", "no-cache");
        headers.add("Priority", "u=1, i");
        headers.add("Referer", "https://bot-coin.arenavs.com/");
        headers.add("Sec-Ch-Ua", "\"Not/A)Brand\";v=\"8\", \"Chromium\";v=\"126\", \"Google Chrome\";v=\"126\"");
        headers.add("Sec-Ch-Ua-Mobile", "?0");
        headers.add("Sec-Ch-Ua-Platform", "\"Windows\"");
        headers.add("Sec-Fetch-Dest", "empty");
        headers.add("Sec-Fetch-Mode", "cors");
        headers.add("Sec-Fetch-Site", "same-site");
        headers.add("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/125.0.0.0 Safari/537.36");
        return headers;
    }

    private MultiMap getHeaders(Profile profile) {
        final var headers = getHeaders();
        headers.add("At", profile.getQueryId());
        return headers;
    }

    private MultiMap getHeaders(Profile profile, JsonObject req) {
        var headers = getHeaders(profile);
        headers.add("Content-Length", String.valueOf(req.toBuffer().length()));
        headers.add("Content-Type", "application/json");
        return headers;
    }

    private MultiMap getHeaders(Profile profile, String req) {
        var headers = getHeaders(profile);
        headers.add("Content-Length", String.valueOf(req.length()));
        return headers;
    }

    private MultiMap getHeaders(JsonObject req) {
        var headers = getHeaders();
        headers.add("Content-Length", String.valueOf(req.toBuffer().length()));
        return headers;
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private JsonObject getBody(Buffer buffer) {
        return new JsonObject(buffer);
    }

    private JsonObject getData(Buffer buffer) {
        return getBody(buffer).getJsonObject(R_DATA);
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private Long getNextClaimedAt(JsonObject object) {
        var farmEnd = object.getString(R_FARM_END, "0");
        return Long.parseLong(farmEnd);
    }

}
