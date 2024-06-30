package dev.hieplp.telegram.bot.service.impl;

import dev.hieplp.telegram.bot.common.constant.StatusCode;
import dev.hieplp.telegram.bot.common.model.CexpProfile;
import dev.hieplp.telegram.bot.common.util.ClientUtil;
import dev.hieplp.telegram.bot.common.util.RandomUserAgent;
import dev.hieplp.telegram.bot.common.util.TelegramUtil;
import dev.hieplp.telegram.bot.common.util.TimeUtil;
import dev.hieplp.telegram.bot.service.CexpService;
import io.vertx.core.Future;
import io.vertx.core.MultiMap;
import io.vertx.core.Promise;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class CexpServiceImpl implements CexpService {

    private static final String HOST = "https://cexp.cex.io/api";

    private static final Map<String, CexpProfile> profiles = new ConcurrentHashMap<>();

    private final Vertx vertx;

    public CexpServiceImpl(Vertx vertx) {
        this.vertx = vertx;
    }

    @Override
    public void register(List<CexpProfile> cexpProfiles) {
        log.info("Registering CEXP with data: {}", cexpProfiles);
        cexpProfiles.forEach(profile -> {
            log.debug("Registering CEXP with data: {}", profile);

            final var userData = TelegramUtil.getUserData(profile.getQueryId());
            if (ObjectUtils.isEmpty(userData)) {
                log.error("User data is empty for profile: {}", profile);
                return;
            }

            var user = new JsonObject(userData);
            profile.setDevAuthData(user.getLong("id"));

            profiles.put(profile.getPhone(), profile);
        });
        log.debug("Registered CEXP profiles: {}", profiles);
    }

    @Override
    public void claim(String phone) {
        log.info("Claim CEXP for phone: {}", phone);

        var profile = profiles.get(phone);

        if (ObjectUtils.isEmpty(profile)) {
            log.error("Profile not found for phone: {}", phone);
            return;
        }

        getUserInfo(phone, profile)
                .onSuccess(cexpProfile -> {
                    log.debug("Claimed CEXP for phone: {} with profile: {}", phone, cexpProfile);
                    claim(phone, cexpProfile)
                            .onSuccess((claimRes) -> {
                                log.debug("Claimed CEXP for phone: {} with result: {}", phone, claimRes);
                                start(phone, claimRes)
                                        .onSuccess((startRes) -> log.debug("Started CEXP for phone: {} with result: {}", phone, startRes))
                                        .onFailure(e -> log.error("Failed to start CEXP for phone: {}", phone, e));
                            })
                            .onSuccess((claimRes) -> {
                                claimTaps(phone, claimRes)
                                        .onSuccess((claimTapsRes) -> log.debug("Claimed CEXP taps for phone: {} with result: {}", phone, claimTapsRes))
                                        .onFailure(e -> log.error("Failed to claim CEXP taps for phone: {}", phone, e));
                            })
                            .onFailure(e -> log.error("Failed to claim CEXP for phone: {}", phone, e));
                })
                .onFailure(e -> log.error("Failed to claim CEXP for phone: {}", phone, e));
    }

    @Override
    public Future<CexpProfile> getUserInfo(String phone, CexpProfile profile) {
        log.info("Get CEXP user info for phone: {}", phone);
        log.debug("Get CEXP user info for phone: {} with profile: {}", phone, profile);

        if (!profile.isFarmEnded()) {
            log.debug("Farm not ended for phone: {}", phone);
            return Future.succeededFuture(profile);
        }

        var promise = Promise.<CexpProfile>promise();

        var payload = getAuthBody(profile);
        payload.put("data", new JsonObject());

        ClientUtil.getWebClient(vertx, profile)
                .postAbs(HOST + "/getUserInfo")
                .putHeaders(getHeaders(payload))
                .sendJsonObject(payload)
                .onSuccess((res) -> {
                    if (!StatusCode.SUCCESS.equals(res.statusCode())) {
                        log.error("Failed to get CEXP user info for phone: {} with status code: {}", phone, res.statusCode());
                        promise.fail("Failed to get CEXP user info for phone: " + phone);
                        return;
                    }

                    var body = res.bodyAsJsonObject();
                    log.debug("Get CEXP user info for phone: {} with body: {}", phone, body);

                    var data = body.getJsonObject("data");
                    profiles.put(phone, appendProfileData(profile, data));

                    promise.complete(profile);
                })
                .onFailure((e) -> {
                    log.error("Failed to get CEXP user info for phone: {}", phone, e);
                    promise.fail(e);
                });

        return promise.future();
    }

    @Override
    public Future<CexpProfile> claimTaps(String phone, CexpProfile profile) {
        log.info("Claim CEXP taps for phone: {}", phone);

        if (profile.getAvailableTaps() < 1) {
            log.debug("No available taps for phone: {}", phone);
            return Future.succeededFuture(profile);
        }

        var promise = Promise.<CexpProfile>promise();

        var payload = getAuthBody(profile);
        payload.put("data", new JsonObject().put("taps", profile.getAvailableTaps()));

        ClientUtil.getWebClient(vertx, profile)
                .postAbs(HOST + "/claimTaps")
                .putHeaders(getHeaders(payload))
                .sendJsonObject(payload)
                .onSuccess((res) -> {
                    if (!StatusCode.SUCCESS.equals(res.statusCode())) {
                        log.error("Failed to claim CEXP taps for phone: {} with status code: {}", phone, res.statusCode());
                        promise.fail("Failed to claim CEXP taps for phone: " + phone);
                        return;
                    }

                    var body = res.bodyAsJsonObject();
                    log.debug("Claim CEXP taps for phone: {} with body: {}", phone, body);

                    var data = body.getJsonObject("data");
                    profiles.put(phone, appendProfileData(profile, data));

                    promise.complete(profile);
                })
                .onFailure((e) -> {
                    log.error("Failed to claim CEXP taps for phone: {}", phone, e);
                    promise.fail(e);
                });

        return promise.future();
    }

    @Override
    public Future<CexpProfile> claim(String phone, CexpProfile profile) {
        log.info("Claim farming CEXP for phone: {}", phone);
        log.debug("Claim CEXP for phone: {} with profile: {}", phone, profile);

        if (!profile.isFarmEnded()) {
            log.debug("Farm ended for phone: {}", phone);
            return Future.succeededFuture(profile);
        }

        var promise = Promise.<CexpProfile>promise();

        var payload = getEmptyAuthBody(profile);

        ClientUtil.getWebClient(vertx, profile)
                .postAbs(HOST + "/claimFarm")
                .putHeaders(getHeaders(payload))
                .sendJsonObject(payload)
                .onSuccess((res) -> {
                    if (!StatusCode.SUCCESS.equals(res.statusCode())) {
                        log.error("Failed to claim CEXP for phone: {} with status code: {}", phone, res.statusCode());
                        promise.fail("Failed to claim CEXP for phone: " + phone);
                        return;
                    }

                    var body = res.bodyAsJsonObject();
                    log.debug("Claim CEXP for phone: {} with body: {}", phone, body);

                    profiles.put(phone, profile);

                    promise.complete(profile);
                })
                .onFailure((e) -> {
                    log.error("Failed to claim CEXP for phone: {}", phone, e);
                    promise.fail(e);
                });

        return promise.future();
    }

    @Override
    public Future<CexpProfile> start(String phone, CexpProfile profile) {
        log.info("Start farming CEXP for phone: {}", phone);
        log.debug("Start CEXP for phone: {} with profile: {}", phone, profile);

        if (!profile.isFarmEnded()) {
            log.debug("Can't start farming CEXP for phone: {} because it's not ended yet", phone);
            return Future.succeededFuture(profile);
        }

        var promise = Promise.<CexpProfile>promise();

        var payload = getEmptyAuthBody(profile);

        ClientUtil.getWebClient(vertx, profile)
                .postAbs(HOST + "/startFarm")
                .putHeaders(getHeaders(payload))
                .sendJsonObject(payload)
                .onSuccess((res) -> {
                    if (!StatusCode.SUCCESS.equals(res.statusCode())) {
                        log.error("Failed to start CEXP for phone: {} with status code: {}", phone, res.statusCode());
                        promise.fail("Failed to start CEXP for phone: " + phone);
                        return;
                    }

                    var body = res.bodyAsJsonObject();
                    log.debug("Start CEXP for phone: {} with body: {}", phone, body);

                    var data = body.getJsonObject("data");
                    profiles.put(phone, appendProfileData(profile, data));

                    promise.complete(profile);
                })
                .onFailure((e) -> {
                    log.error("Failed to start CEXP for phone: {}", phone, e);
                    promise.fail(e);
                });

        return promise.future();
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private MultiMap getHeaders() {
        var headers = MultiMap.caseInsensitiveMultiMap();
        headers.add("accept", "application/json, text/plain, */*");
        headers.add("accept-language", "en-US,en;q=0.9");
        headers.add("content-type", "application/json");
        headers.add("origin", "https://cexp.cex.io");
        headers.add("priority", "u=1, i");
        headers.add("referer", "https://cexp.cex.io/");
        headers.add("sec-ch-ua", "\"Google Chrome\";v=\"125\", \"Chromium\";v=\"125\", \"Not.A/Brand\";v=\"24\"");
        headers.add("sec-ch-ua-mobile", "?0");
        headers.add("sec-ch-ua-platform", "\"Linux\"");
        headers.add("sec-fetch-dest", "empty");
        headers.add("sec-fetch-mode", "cors");
        headers.add("sec-fetch-site", "same-origin");
        headers.add("user-agent", RandomUserAgent.getRandomUserAgent());
        return headers;
    }

    private MultiMap getHeaders(JsonObject payload) {
        var headers = getHeaders();
        headers.add("content-length", String.valueOf(payload.toBuffer().length()));
        return headers;
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private JsonObject getAuthBody(CexpProfile profile) {
        var payload = new JsonObject();
        payload.put("devAuthData", profile.getDevAuthData());
        payload.put("authData", profile.getQueryId());
        payload.put("platform", "android");
        return payload;
    }

    private JsonObject getEmptyAuthBody(CexpProfile profile) {
        var payload = getAuthBody(profile);
        payload.put("data", new JsonObject());
        return payload;
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private CexpProfile appendProfileData(CexpProfile profile, JsonObject data) {
        var farmStartedAt = data.getString("farmStartedAt");
        var farmStartedAtMillis = TimeUtil.toMillis(farmStartedAt);
        var farmEndTimeAtMillis = farmStartedAtMillis + Duration.ofMinutes(4 * 60).toMillis();
        profile.setFarmStartedAt(farmStartedAtMillis);
        profile.setFarmEndedAt(farmEndTimeAtMillis);

        if (data.containsKey("availableTaps")) {
            var availableTaps = data.getInteger("availableTaps");
            profile.setAvailableTaps(availableTaps);
        }

        return profile;
    }

}
