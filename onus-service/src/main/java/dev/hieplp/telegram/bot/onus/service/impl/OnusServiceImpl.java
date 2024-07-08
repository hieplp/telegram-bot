package dev.hieplp.telegram.bot.onus.service.impl;

import dev.hieplp.telegram.bot.common.exception.NotFoundException;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.onus.config.Profile;
import dev.hieplp.telegram.bot.onus.service.OnusService;
import io.vertx.core.Future;
import io.vertx.core.MultiMap;
import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;

import java.time.Duration;
import java.util.List;

import static dev.hieplp.telegram.bot.onus.verticle.OnusVerticle.PROFILES;


@Slf4j
public class OnusServiceImpl implements OnusService {

    private static final String HOST = "https://bot-game.goonus.io/api/v1";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private static final String R_INIT_DATA = "initData";
    private static final String R_CLICK_NUMBER_LEFT = "clickNumberLeft";
    private static final String R_WAITING_CLICK_TIME = "waitingClickTime";
    private static final String R_IS_CLAIMABLE_FARMING = "isClaimableFarming";
    private static final String R_LAST_FARMING_TIME = "lastFarmingTime";
    private static final String R_CLICK = "click";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private final Vertx vertx;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public OnusServiceImpl(Vertx vertx) {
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
    public Future<Profile> getUserInfo(String id) {
        log.info("Get user info for profile: {}", id);

        final var profile = getProfile(id);

        var currentTimeMillis = System.currentTimeMillis();
        if (currentTimeMillis < profile.getWaitingClickTime() && profile.cannotStartFarming()) {
            log.info("Don't need to get user info for profile: {}", id);
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            final var req = getAuthReq(profile);
            final var headers = getHeaders(req);
            WebUtil.post(vertx, HOST + "/me", profile, headers, req)
                    .onSuccess(buffer -> {
                        log.info("Get user info response: {}", buffer);
                        var data = getBody(buffer);
                        updateProfile(profile, data);
                        saveProfile(id, profile);
                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Get user info failed", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    @Override
    public void claim(String id) {
        log.info("Claim for profile: {}", id);
        getUserInfo(id)
                .onSuccess(profile -> {
                    log.debug("Claim for profile: {}", profile);

                    claimClicks(id)
                            .onSuccess(v -> log.info("Claim clicks successfully"))
                            .onFailure(throwable -> log.error("Claim clicks failed", throwable));

                    claimFarming(id)
                            .onSuccess(claimRes -> {
                                log.debug("Claim farming for profile: {} successfully: {}", id, claimRes);
                                startFarming(id)
                                        .onSuccess(startRes -> log.debug("Start farming for profile: {} successfully: {}", id, startRes))
                                        .onFailure(throwable -> log.error("Start farming failed for profile: {}", id, throwable));
                            })
                            .onFailure(throwable -> log.error("Claim farming failed for profile: {}", id, throwable));
                })
                .onFailure(throwable -> log.error("Claim failed", throwable));
    }

    @Override
    public Future<Void> claimClicks(String id) {
        log.info("Claim clicks for profile: {}", id);
        final var profile = getProfile(id);

        if (profile.getClickNumberLeft() < 1) {
            log.info("No clicks left for profile: {}", id);
            return Future.succeededFuture();
        }

        return Future.future(promise -> {
            final var req = getAuthReq(profile);
            req.put(R_CLICK, profile.getClickNumberLeft());

            final var headers = getHeaders(req);

            WebUtil.post(vertx, HOST + "/claimClick", profile, headers, req)
                    .onSuccess(buffer -> {
                        log.info("Claim clicks response: {}", buffer);
                        var data = getBody(buffer);
                        updateProfile(profile, data);
                        saveProfile(id, profile);
                        promise.complete();
                    })
                    .onFailure(throwable -> {
                        log.error("Claim clicks failed", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    @Override
    public Future<Profile> startFarming(String id) {
        log.info("Start farming for profile: {}", id);

        final var profile = getProfile(id);

        if (profile.cannotStartFarming()) {
            log.info("Farming is already started for profile: {}", id);
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            final var req = getAuthReq(profile);
            final var headers = getHeaders(req);
            WebUtil.post(vertx, HOST + "/startFarm", profile, headers, req)
                    .onSuccess(buffer -> {
                        log.debug("Start farming response: {}", buffer);
                        profile.setNextClaimedAt(getNextClaimedAt());
                        saveProfile(id, profile);
                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Start farming failed", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    @Override
    public Future<Profile> claimFarming(String id) {
        log.info("Claim farming for profile: {}", id);

        final var profile = getProfile(id);
        if (!profile.getIsClaimable()) {
            log.info("Farming is not claimable for profile: {}", id);
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            final var req = getAuthReq(profile);
            final var headers = getHeaders(req);
            WebUtil.post(vertx, HOST + "/claimFarm", profile, headers, req)
                    .onSuccess(buffer -> {
                        log.debug("Claim farming response: {}", buffer);
                        profile.setIsClaimable(false);
                        saveProfile(id, profile);
                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.debug("Claim farming failed", throwable);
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
                .add("Accept", "*/*")
                .add("Accept-Encoding", "gzip, deflate, br, zstd")
                .add("Accept-Language", "zh-CN,zh;q=0.9")
                .add("Access-Control-Allow-Origin", "*")
                .add("Content-Type", "application/json")
                .add("Origin", "https://onx.goonus.io")
                .add("Referer", "https://onx.goonus.io/")
                .add("Sec-Fetch-Dest", "empty")
                .add("Sec-Fetch-Mode", "cors")
                .add("Sec-Fetch-Site", "same-site")
                .add("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36")
                ;
    }

    private MultiMap getHeaders(JsonObject req) {
        final var headers = getHeaders();
        headers.add("Content-Length", String.valueOf(req.toBuffer().length()));
        return headers;
    }

    private JsonObject getAuthReq(Profile profile) {
        final var req = new JsonObject();
        req.put(R_INIT_DATA, profile.getQueryId());
        return req;
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private JsonObject getBody(Buffer buffer) {
        return new JsonObject(buffer);
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private void updateProfile(Profile profile, JsonObject data) {
        profile
                .setClickNumberLeft(data.getLong(R_CLICK_NUMBER_LEFT, profile.getClickNumberLeft()))
                .setWaitingClickTime(data.getLong(R_WAITING_CLICK_TIME, profile.getWaitingClickTime()))
                .setIsClaimable(data.getBoolean(R_IS_CLAIMABLE_FARMING, profile.getIsClaimable()))
                .setNextClaimedAt(getNextClaimedAt(data.getLong(R_LAST_FARMING_TIME, 0L)));
        ;
    }

    private Long getNextClaimedAt() {
        return getNextClaimedAt(System.currentTimeMillis());
    }

    private Long getNextClaimedAt(Long lastFarmingTime) {
        return lastFarmingTime + Duration.ofHours(4).toMillis();
    }
}
