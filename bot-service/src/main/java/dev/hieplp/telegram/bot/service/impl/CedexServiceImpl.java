package dev.hieplp.telegram.bot.service.impl;

import dev.hieplp.telegram.bot.common.constant.StatusCode;
import dev.hieplp.telegram.bot.common.model.CedexProfile;
import dev.hieplp.telegram.bot.common.util.CexUtil;
import dev.hieplp.telegram.bot.common.util.ClientUtil;
import dev.hieplp.telegram.bot.common.util.RandomUserAgent;
import dev.hieplp.telegram.bot.common.util.TelegramUtil;
import dev.hieplp.telegram.bot.service.CedexService;
import io.vertx.core.Future;
import io.vertx.core.MultiMap;
import io.vertx.core.Promise;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class CedexServiceImpl implements CedexService {

    private static final String HOST = "https://cdxp.cedex.io/api";

    private final Map<String, CedexProfile> profiles = new ConcurrentHashMap<>();

    private final Vertx vertx;

    public CedexServiceImpl(Vertx vertx) {
        this.vertx = vertx;
    }

    @Override
    public void register(List<CedexProfile> cedexProfiles) {
        log.info("Registering CEDEX profiles: {}", cedexProfiles);
        cedexProfiles.forEach(profile -> {
            log.debug("Registering CEDEX profile: {}", profile);

            final var userData = TelegramUtil.getUserData(profile.getQueryId());
            if (ObjectUtils.isEmpty(userData)) {
                log.error("User data not found for phone: {}", profile.getPhone());
                return;
            }

            var user = new JsonObject(userData);
            profile.setDevAuthData(user.getLong("id"));

            profiles.put(profile.getPhone(), profile);
        });
        log.debug("Registered CEDEX profiles: {}", profiles);
    }

    @Override
    public void claim(String phone) {
        log.info("Claim CEDEX for phone: {}", phone);

        var profile = profiles.get(phone);

        if (ObjectUtils.isEmpty(profile)) {
            log.error("Profile not found for phone: {}", phone);
            return;
        }

        getUserInfo(phone, profile)
                .onSuccess((res) -> {
                    log.debug("Claim CEDEX for phone: {} with profile: {}", phone, res);
                    claim(phone, res)
                            .onSuccess((claimRes) -> {
                                log.debug("Claimed CEDEX for phone: {} with profile: {}", phone, claimRes);
                                start(phone, claimRes)
                                        .onSuccess((startRes) -> log.debug("Started CEDEX for phone: {} with profile: {}", phone, startRes))
                                        .onFailure((startErr) -> log.error("Failed to start CEDEX for phone: {}", phone, startErr));
                            })
                            .onFailure((claimErr) -> log.error("Failed to claim CEDEX for phone: {}", phone, claimErr));
                })
                .onFailure((err) -> log.error("Failed to get CEDEX user info for phone: {}", phone, err));
    }

    @Override
    public Future<CedexProfile> getUserInfo(String phone, CedexProfile profile) {
        log.info("Get CEDEX user info for phone: {}", phone);
        log.debug("Get CEDEX user info for phone: {} with profile: {}", phone, profile);

        if (!profile.isFarmEnded()) {
            log.debug("CEDEX farm not ended for phone: {}", phone);
            return Future.succeededFuture(profile);
        }

        var promise = Promise.<CedexProfile>promise();

        var payload = getEmptyAuthBody(profile);

        ClientUtil.getWebClient(vertx, profile)
                .postAbs(HOST + "/getUserInfo")
                .putHeaders(getHeaders(payload))
                .sendJsonObject(payload)
                .onSuccess((res) -> {
                    if (!StatusCode.SUCCESS.equals(res.statusCode())) {
                        log.error("Failed to get CEDEX user info for phone: {} with status code: {}", phone, res.statusCode());
                        promise.fail("Failed to get CEDEX user info for phone: " + phone);
                        return;
                    }

                    var body = res.bodyAsJsonObject();
                    log.debug("CEDEX user info for phone: {} is: {}", phone, body);

                    var data = body.getJsonObject("data");
                    profiles.put(phone, appendProfileData(profile, data));

                    promise.complete(profile);
                })
                .onFailure((err) -> {
                    log.error("Failed to get CEDEX user info for phone: {}", phone, err);
                    promise.fail(err);
                });

        return promise.future();
    }

    @Override
    public Future<CedexProfile> claim(String phone, CedexProfile profile) {
        log.info("Claim farming CEDEX for phone: {}", phone);
        log.debug("Claim farming CEDEX for phone: {} with profile: {}", phone, profile);

        if (profile.getFarmEndedAt().equals(0L)) {
            log.debug("Cannot claim CEDEX for phone: {} because farm not started", phone);
            return Future.succeededFuture(profile);
        }

        if (!profile.isFarmEnded()) {
            log.debug("Cannot claim CEDEX for phone: {} because farm not ended", phone);
            return Future.succeededFuture(profile);
        }

        var promise = Promise.<CedexProfile>promise();

        var payload = getEmptyAuthBody(profile);

        ClientUtil.getWebClient(vertx, profile)
                .postAbs(HOST + "/claimFarm")
                .putHeaders(getHeaders(payload))
                .sendJsonObject(payload)
                .onSuccess((res) -> {

                    if (StatusCode.INTERNAL_SERVER_ERROR.equals(res.statusCode())) {
                        var body = res.bodyAsJsonObject();
                        var data = body.getJsonObject("data");
                        var reason = data.getString("reason");

                        if (reason.contains("start")) {
                            log.info("CEDEX farm not started for phone: {}", phone);
                            promise.complete(profile);
                            return;
                        }
                    }

                    if (!StatusCode.SUCCESS.equals(res.statusCode())) {
                        log.error("Failed to claim CEDEX for phone: {} with status code: {}", phone, res.statusCode());
                        promise.fail("Failed to claim CEDEX for phone: " + phone);
                        return;
                    }

                    var body = res.bodyAsJsonObject();
                    log.debug("Claim CEDEX for phone: {} is: {}", phone, body);

                    var data = body.getJsonObject("data");
                    profiles.put(phone, appendProfileData(profile, data));

                    promise.complete(profile);
                })
                .onFailure((err) -> {
                    log.error("Failed to claim CEDEX for phone: {}", phone, err);
                    promise.fail(err);
                });

        return promise.future();
    }

    @Override
    public Future<CedexProfile> start(String phone, CedexProfile profile) {
        log.info("Start farming CEDEX for phone: {}", phone);
        log.debug("Start farming CEDEX for phone: {} with profile: {}", phone, profile);

        if (!profile.isFarmEnded()) {
            log.debug("Cannot start CEDEX for phone: {} because farm not ended", phone);
            return Future.succeededFuture(profile);
        }

        var promise = Promise.<CedexProfile>promise();

        var payload = getEmptyAuthBody(profile);

        ClientUtil.getWebClient(vertx, profile)
                .postAbs(HOST + "/startFarm")
                .putHeaders(getHeaders(payload))
                .sendJsonObject(payload)
                .onSuccess((res) -> {
                    if (!StatusCode.SUCCESS.equals(res.statusCode())) {
                        log.error("Failed to start CEDEX for phone: {} with status code: {}", phone, res.statusCode());
                        promise.fail("Failed to start CEDEX for phone: " + phone);
                        return;
                    }

                    var body = res.bodyAsJsonObject();
                    log.debug("Start CEDEX for phone: {} is: {}", phone, body);

                    var data = body.getJsonObject("data");
                    profiles.put(phone, appendProfileData(profile, data));

                    promise.complete(profile);
                })
                .onFailure((err) -> {
                    log.error("Failed to start CEDEX for phone: {}", phone, err);
                    promise.fail(err);
                });

        return promise.future();
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private MultiMap getHeaders() {
        var headers = MultiMap.caseInsensitiveMultiMap();
        headers.add("accept", "application/json, text/plain, */*");
        headers.add("accept-language", "en-US,en;q=0.9");
        headers.add("content-type", "application/json");
        headers.add("origin", "https://cdxp.cedex.io");
        headers.add("priority", "u=1, i");
        headers.add("referer", "https://cdxp.cedex.io/");
        headers.add("sec-ch-ua-mobile", "?0");
        headers.add("sec-ch-ua-platform", "\"Linux\"");
        headers.add("sec-fetch-dest", "empty");
        headers.add("sec-fetch-mode", "cors");
        headers.add("sec-fetch-site", "same-origin");
        headers.add("sec-ch-ua", "\"Google Chrome\";v=\"125\", \"Chromium\";v=\"125\", \"Not.A/Brand\";v=\"24\"");
        headers.add("user-agent", RandomUserAgent.getRandomUserAgent());
        return headers;
    }

    private MultiMap getHeaders(JsonObject payload) {
        var headers = getHeaders();
        headers.add("content-length", String.valueOf(payload.encode().length()));
        return headers;
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private JsonObject getAuthBody(CedexProfile profile) {
        var payload = new JsonObject();
        payload.put("devAuthData", profile.getDevAuthData());
        payload.put("authData", profile.getQueryId());
        payload.put("platform", "android");
        return payload;
    }

    private JsonObject getEmptyAuthBody(CedexProfile profile) {
        var payload = getAuthBody(profile);
        payload.put("data", new JsonObject());
        return payload;
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private CedexProfile appendProfileData(CedexProfile profile, JsonObject data) {
        profile.setFarmEndedAt(CexUtil.getFarmEndedAt(data, profile.getFarmEndedAt()));
        return profile;
    }
}
