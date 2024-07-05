package dev.hieplp.telegram.bot.pixel.service.impl;

import dev.hieplp.telegram.bot.common.exception.NotFoundException;
import dev.hieplp.telegram.bot.common.util.TelegramUtil;
import dev.hieplp.telegram.bot.common.util.TimeUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.pixel.config.DailyCombo;
import dev.hieplp.telegram.bot.pixel.config.Pet;
import dev.hieplp.telegram.bot.pixel.config.Profile;
import dev.hieplp.telegram.bot.pixel.service.PixelService;
import io.vertx.core.Future;
import io.vertx.core.MultiMap;
import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.ObjectUtils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;

import static dev.hieplp.telegram.bot.pixel.verticle.PixelVerticle.COMBO_FILE;
import static dev.hieplp.telegram.bot.pixel.verticle.PixelVerticle.PROFILES;


@Slf4j
public class PixelServiceImpl implements PixelService {

    private static final String HOST = "https://api-clicker.pixelverse.xyz/api";

    private static final String RAWR = "adwawdasfajfklasjglrejnoierjboivrevioreboidwa";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private static final String R_NEXT_FULL_RESTORATION_DATE = "nextFullRestorationDate";
    private static final String R_TODAY_REWARD_AVAILABLE = "todaysRewardAvailable";
    private static final String R_STATUS = "status";
    private static final String R_AVAILABLE_OPTIONS = "availableOptions";
    private static final String R_ID = "id";
    private static final String R_CLICKS_COUNT = "clicksCount";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private final Vertx vertx;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public PixelServiceImpl(Vertx vertx) {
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

            final var userId = user.getString(TelegramUtil.T_ID);
            profile.setUserId(userId);

            final var username = user.getString(TelegramUtil.T_USERNAME);
            profile.setUsername(username);

            final var secret = getSecret(userId);
            profile.setSecret(secret);

            PROFILES.put(profile.getId(), profile);
        });
        log.debug("Registered profiles: {}", PROFILES);
    }

    @Override
    public Future<Profile> getUserInfo(String id) {
        log.info("Get user information for profile: {}", id);
        final var profile = getProfile(id);
        return Future.future(promise -> {
            var headers = getHeaders(profile);
            WebUtil.get(vertx, HOST + "/users", profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get user information successfully: {}", buffer);
                        final var body = getBody(buffer);

                        final var clicksCount = body.getLong(R_CLICKS_COUNT, 0L);
                        profile.setClicksCount(clicksCount);

                        saveProfile(id, profile);

                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Error while getting user information", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    @Override
    public void claim(String id) {
        log.info("Claim profile: {}", id);
        getMining(id)
                .onSuccess(profileRes -> {
                    log.debug("Claimed profile successfully: {}", profileRes);
                    claimMining(id)
                            .onSuccess(miningRes -> log.debug("Claimed mining successfully: {}", miningRes))
                            .onFailure(throwable -> log.error("Error while claiming mining: {}", id, throwable));
                })
                .onFailure(throwable -> log.error("Error while claiming profile: {}", id, throwable));
    }

    @Override
    public Future<Profile> getMining(String id) {
        log.info("Get mining for profile: {}", id);

        final var profile = getProfile(id);

        if (profile.canNotClaimMining()) {
            log.info("Failed to get mining for profile: {} because it's not time yet", id);
            log.debug("Current time: {}, next claimed at: {}", System.currentTimeMillis(), profile.getNextMiningClaimedAt());
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            WebUtil.get(vertx, HOST + "/mining/progress", profile, getHeaders(profile))
                    .onSuccess(buffer -> {
                        log.debug("Get mining successfully: {}", buffer);
                        final var body = getBody(buffer);
                        profile.setNextMiningClaimedAt(getNextClaimedAt(body));
                        saveProfile(id, profile);
                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Error while getting mining", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    @Override
    public Future<Profile> claimMining(String id) {
        log.info("Claim mining for profile: {}", id);

        final var profile = getProfile(id);

        if (profile.canNotClaimMining()) {
            log.info("Failed to claim mining for profile: {} because it's not time yet", id);
            log.debug("Current time: {}, next claimed at: {}", System.currentTimeMillis(), profile.getNextMiningClaimedAt());
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            var req = "";
            var headers = getHeaders(profile, req);
            WebUtil.post(vertx, HOST + "/mining/claim", profile, headers, Buffer.buffer(req))
                    .onSuccess(buffer -> {
                        log.debug("Claim mining successfully: {}", buffer);
                        final var body = getBody(buffer);
                        profile.setNextMiningClaimedAt(getNextClaimedAt(body));
                        saveProfile(id, profile);
                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Error while claiming mining", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    @Override
    public void checkin(String id) {
        log.info("Checkin profile: {}", id);
        getDaily(id)
                .onSuccess(canCheckin -> {
                    log.debug("Checked in profile successfully: {}", canCheckin);
                    if (!canCheckin) {
                        log.info("Failed to checkin profile: {} because the reward is not available", id);
                        return;
                    }
                    claimDaily(id)
                            .onSuccess(claimRes -> log.debug("Claimed daily successfully: {}", claimRes))
                            .onFailure(throwable -> log.error("Error while claiming daily: {}", id, throwable));
                })
                .onFailure(throwable -> log.error("Error while checking in profile: {}", id, throwable));
    }

    @Override
    public Future<Boolean> getDaily(String id) {
        log.info("Get daily for profile: {}", id);

        final var profile = getProfile(id);

        return Future.future(promise -> {
            WebUtil.get(vertx, HOST + "/daily-rewards", profile, getHeaders(profile))
                    .onSuccess(buffer -> {
                        log.debug("Get daily successfully: {}", buffer);
                        final var body = getBody(buffer);
                        final var todayRewardAvailable = body.getBoolean(R_TODAY_REWARD_AVAILABLE, false);
                        promise.complete(todayRewardAvailable);
                    })
                    .onFailure(throwable -> {
                        log.error("Error while getting daily", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    @Override
    public Future<Profile> claimDaily(String id) {
        log.info("Claim daily for profile: {}", id);

        final var profile = getProfile(id);

        if (profile.canNotCheckin()) {
            log.info("Failed to claim daily for profile: {} because it's not time yet", id);
            log.debug("Current time: {}, next claimed at: {}", System.currentTimeMillis(), profile.getNextCheckinAt());
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            var req = "";
            var headers = getHeaders(profile, req);
            WebUtil.post(vertx, HOST + "/daily-rewards/claim", profile, headers, Buffer.buffer(req))
                    .onSuccess(buffer -> {
                        log.debug("Claim daily successfully: {}", buffer);
                        profile.setNextCheckinAt(getNextCheckin());
                        saveProfile(id, profile);
                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Error while claiming daily", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    @Override
    public void dailyCombo(String id) {
        log.info("Daily combo profile: {}", id);
        getDailyCombo(id)
                .onSuccess(combo -> {
                    log.debug("Get daily combo for profile: {} successfully: {}", id, combo);
                    if (combo.canNotClaim()) {
                        log.info("Failed to claim daily combo for profile: {} because the reward is not available", id);
                        return;
                    }
                    claimDailyCombo(id, combo)
                            .onSuccess(claimRes -> log.debug("Claimed daily successfully: {}", claimRes))
                            .onFailure(throwable -> log.error("Error while claiming daily combo: {}", id, throwable));
                })
                .onFailure(throwable -> log.error("Error while claim daily combo for profile: {}", id, throwable));
    }

    @Override
    public Future<DailyCombo> getDailyCombo(String id) {
        log.info("Get daily combo for profile: {}", id);
        final var profile = getProfile(id);

        if (profile.canNotCheckin()) {
            log.info("Failed to get daily combo for profile: {} because it's not time yet", id);
            log.debug("Current time: {}, next claimed at: {}", System.currentTimeMillis(), profile.getNextCheckinAt());
            return Future.succeededFuture(DailyCombo.builder()
                    .status("Not available")
                    .build());
        }

        return Future.future(promise -> {
            WebUtil.get(vertx, HOST + "/cypher-games/current", profile, getHeaders(profile))
                    .onSuccess(buffer -> {
                        log.debug("Get daily combo successfully: {}", buffer);

                        final var body = getBody(buffer);

                        final var availableOptions = body.getJsonArray(R_AVAILABLE_OPTIONS);
                        final var options = availableOptions.stream()
                                .map(o -> ((JsonObject) o).getString(R_ID))
                                .toList();

                        promise.complete(DailyCombo.builder()
                                .id(body.getString(R_ID))
                                .status(body.getString(R_STATUS, null))
                                .options(options)
                                .build());
                    })
                    .onFailure(throwable -> {
                        log.error("Error while getting daily combo", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    @Override
    public Future<Profile> claimDailyCombo(String id, DailyCombo combo) {
        log.info("Claim daily combo for profile: {}", id);
        final var profile = getProfile(id);
        return Future.future(promise -> {
            var req = getComboResult(combo.getOptions());
            var headers = getHeaders(profile, req);
            WebUtil.post(vertx, HOST + "/cypher-games/" + combo.getId() + "/answer", profile, headers, req)
                    .onSuccess(buffer -> {
                        log.debug("Claim daily combo successfully: {}", buffer);
                        profile.setNextDailyComboAt(getNextCheckin());
                        saveProfile(id, profile);
                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Error while claiming daily combo", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    @Override
    public void buyPets(String id) {
        log.info("Buy pets for profile: {}", id);
        getUserInfo(id)
                .onSuccess(profile -> {
                    log.debug("Get user information for profile: {} successfully: {}", id, profile);
                    getPets(id)
                            .onSuccess(pets -> {
                                log.debug("Get pets for profile: {} successfully: {}", id, pets);
                            })
                            .onFailure(throwable -> log.error("Error while buying pets for profile: {}", id, throwable));
                });
    }

    @Override
    public Future<List<Pet>> getPets(String id) {
        log.info("Get pets for profile: {}", id);
        var profile = getProfile(id);
        return Future.future(promise -> {
            WebUtil.get(vertx, HOST + "/pets", profile, getHeaders(profile))
                    .onSuccess(buffer -> {
                        log.debug("Get pets successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(throwable -> {
                        log.error("Error while getting pets", throwable);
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
        headers.add("Cache-Control", "no-cache");
        headers.add("Accept-Language", "en,en-US;q=0.9");
        headers.add("Host", "api-clicker.pixelverse.xyz");
        headers.add("Referer", "https://sexyzbot.pxlvrs.io/");
        headers.add("X-Requested-With", "org.telegram.messenger");
        headers.add("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:125.0) Gecko/20100101 Firefox/125.0");
        headers.add("Sec-Ch-Ua", "\"Google Chrome\";v=\"125\", \"Chromium\";v=\"125\", \"Not.A/Brand\";v=\"24\"");
        headers.add("Sec-Fetch-Site", "cross-site");
        return headers;
    }

    private MultiMap getHeaders(Profile profile) {
        final var headers = getHeaders();
        headers.add("Initdata", profile.getQueryId());
        headers.add("Secret", profile.getSecret());
        headers.add("tg-id", profile.getUserId());
        if (ObjectUtils.isNotEmpty(profile.getUsername())) {
            headers.add("username", profile.getUsername());
        }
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

    private Long getNextClaimedAt(JsonObject body) {
        var nextFullRestorationDate = body.getString(R_NEXT_FULL_RESTORATION_DATE, null);
        // Subtract 10 seconds to avoid the risk of missing the next claim
        return TimeUtil.toMillis(nextFullRestorationDate) - Duration.ofSeconds(10).toMillis();
    }

    private Long getNextCheckin() {
        return System.currentTimeMillis() + Duration.ofDays(1).toMillis();
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private String getSecret(String userId) {
        try {
            final var hmacSHA256 = "HmacSHA256";
            var sha256Hmac = Mac.getInstance(hmacSHA256);
            var secretKey = new SecretKeySpec(RAWR.getBytes(StandardCharsets.UTF_8), hmacSHA256);
            sha256Hmac.init(secretKey);
            var hashBytes = sha256Hmac.doFinal(userId.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hashBytes);
        } catch (Exception e) {
            log.error("Error while getting secret", e);
            return null;
        }
    }

    private int[] getComboResult() {
        try {
            final var file = FileUtils.getFile(COMBO_FILE);
            final var lines = FileUtils.readFileToString(file, Charset.defaultCharset());
            String[] numbers = lines.split(",");
            return Arrays.stream(numbers)
                    .mapToInt(Integer::parseInt)
                    .toArray();
        } catch (Exception e) {
            return null;
        }
    }

    private JsonObject getComboResult(List<String> options) {
        final var comboResult = getComboResult();
        if (ObjectUtils.isEmpty(comboResult)) {
            throw new NotFoundException("combo result");
        }

        final var comboIds = Arrays.stream(comboResult)
                .mapToObj(options::get)
                .toArray(String[]::new);

        var result = new JsonObject();
        for (var i = 0; i < comboResult.length; i++) {
            result.put(comboIds[i], i);
        }

        return result;
    }
}
