package dev.hieplp.telegram.bot.cell.service.impl;

import dev.hieplp.telegram.bot.cell.config.Profile;
import dev.hieplp.telegram.bot.cell.service.CellService;
import dev.hieplp.telegram.bot.common.exception.NotFoundException;
import dev.hieplp.telegram.bot.common.util.TimeUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import io.vertx.core.Future;
import io.vertx.core.MultiMap;
import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

import static dev.hieplp.telegram.bot.cell.verticle.CellVerticle.PROFILES;

@Slf4j
public class CellServiceImpl implements CellService {

    private static final String HOST = "https://cellcoin.org";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private static final String R_CELL = "cell";
    private static final String R_STORAGE_FILLS_AT = "storage_fills_at";
    private static final String R_BONUS_CLAIMED_AT = "bonus_claimed_at";
    private static final String R_ENERGY_AMOUNT = "energy_amount";
    private static final String R_CLICKS_AMOUNT = "clicks_amount";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private final Vertx vertx;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public CellServiceImpl(Vertx vertx) {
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
        getSession(id)
                .onSuccess(sessionRes -> {
                    log.debug("Session for claim: {}", sessionRes);
                    claimStorage(id)
                            .onSuccess(claimRes -> log.debug("Claimed storage for profile: {} successfully", id))
                            .onFailure(throwable -> log.error("Error while claiming storage", throwable));

                    claimTaps(id)
                            .onSuccess(claimRes -> log.debug("Claimed taps for profile: {} successfully", id))
                            .onFailure(throwable -> log.error("Error while claiming taps", throwable));
                })
                .onFailure(throwable -> log.error("Claim failed", throwable));
    }

    @Override
    public Future<Profile> getSession(String id) {
        log.info("Get session for profile: {}", id);

        final var profile = getProfile(id);

        return Future.future(promise -> {
            var headers = getHeaders(profile);
            WebUtil.get(vertx, HOST + "/users/session", profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get session response: {}", buffer);

                        //
                        var cell = getCell(buffer.toJsonObject());
                        profile
                                .setStorageFillsAt(getStorageFillsAt(cell))
                                .setBonusClaimedAt(getBonusClaimedAt(cell))
                                .setEnergyAmount(getEnergyAmount(cell));

                        // Save profile
                        saveProfile(id, profile);

                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Get session failed", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    @Override
    public Future<Profile> claimStorage(String id) {
        log.info("Claim storage for profile: {}", id);

        final var profile = getProfile(id);

        if (profile.canNotClaimStorage()) {
            log.debug("Can not claim storage for profile: {} because time is not reached", id);
            log.debug("Current time: {}, storage fills at: {}", System.currentTimeMillis(), profile.getStorageFillsAt());
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            var req = "";
            var headers = getHeaders(profile, "");
            WebUtil.post(vertx, HOST + "/cells/claim_storage", profile, headers, Buffer.buffer(req))
                    .onSuccess(buffer -> {
                        log.debug("Claim storage response: {}", buffer);

                        //
                        var cell = getCell(buffer.toJsonObject());
                        profile
                                .setStorageFillsAt(getStorageFillsAt(cell))
                                .setEnergyAmount(getEnergyAmount(cell))
                                .setBonusClaimedAt(getBonusClaimedAt(cell));

                        // Save profile
                        saveProfile(id, profile);

                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Claim storage failed", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    @Override
    public Future<Profile> claimTaps(String id) {
        log.info("Claim taps for profile: {}", id);

        final var profile = getProfile(id);

        if (profile.canNotClaimTaps()) {
            log.debug("Can not claim taps for profile: {} because there is no energy", id);
            log.debug("Current energy: {}", profile.getEnergyAmount());
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            var req = new JsonObject();
            req.put(R_CLICKS_AMOUNT, profile.getEnergyAmount());
            var headers = getHeaders(profile, req);
            WebUtil.post(vertx, HOST + "/cells/submit_clicks", profile, headers, req)
                    .onSuccess(buffer -> {
                        log.debug("Claim taps response: {}", buffer);

                        //
                        var cell = getCell(buffer.toJsonObject());
                        profile
                                .setStorageFillsAt(getStorageFillsAt(cell))
                                .setEnergyAmount(getEnergyAmount(cell))
                                .setBonusClaimedAt(getBonusClaimedAt(cell));

                        // Save profile
                        saveProfile(id, profile);

                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Claim taps failed", throwable);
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
        headers.add("Accept", "*/*");
//        headers.add("Accept-Encoding", "gzip, deflate, br, zstd");
        headers.add("Accept-Language", "en-US,en;q=0.9");
        headers.add("Cache-Control", "no-cache");
        headers.add("Connection", "keep-alive");
        headers.add("Host", "cellcoin.org");
        headers.add("Origin", "https://cell-frontend.s3.us-east-1.amazonaws.com");
        headers.add("Pragma", "no-cache");
        headers.add("Priority", "u=1, i");
        headers.add("Referer", "https://cell-frontend.s3.us-east-1.amazonaws.com/");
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
        headers.add("Authorization", profile.getQueryId());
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
    private JsonObject getCell(JsonObject res) {
        return res.getJsonObject(R_CELL, new JsonObject());
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    public Long getStorageFillsAt(JsonObject cell) {
        var fillsAt = cell.getString(R_STORAGE_FILLS_AT, null);
        if (fillsAt == null) {
            return 0L;
        }
        return TimeUtil.toMillis(fillsAt);
    }

    public Long getBonusClaimedAt(JsonObject cell) {
        var claimedAt = cell.getString(R_BONUS_CLAIMED_AT, null);
        if (claimedAt == null) {
            return 0L;
        }
        return TimeUtil.toMillis(claimedAt);
    }

    public Long getEnergyAmount(JsonObject cell) {
        return cell.getLong(R_ENERGY_AMOUNT, 0L);
    }
}
