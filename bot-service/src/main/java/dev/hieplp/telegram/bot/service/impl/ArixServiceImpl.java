package dev.hieplp.telegram.bot.service.impl;

import dev.hieplp.telegram.bot.common.constant.StatusCode;
import dev.hieplp.telegram.bot.common.exception.UnknownException;
import dev.hieplp.telegram.bot.common.model.ArixProfile;
import dev.hieplp.telegram.bot.common.util.ClientUtil;
import dev.hieplp.telegram.bot.service.ArixService;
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
public class ArixServiceImpl implements ArixService {

    private static final String HOST = "https://miner-webapp-pi.vercel.app/api";

    private static final Map<String, ArixProfile> profiles = new ConcurrentHashMap<>();

    private final Vertx vertx;

    public ArixServiceImpl(Vertx vertx) {
        this.vertx = vertx;
    }

    @Override
    public void register(List<ArixProfile> arixProfiles) {
        log.info("Registering Arix profiles: {}", arixProfiles);
        arixProfiles.forEach(profile -> profiles.put(profile.getPhone(), profile));
    }

    @Override
    public void claim(String phone) {
        log.info("Claiming token for phone: {}", phone);

        var profile = profiles.get(phone);

        // There is no arix profile for this phone
        if (ObjectUtils.isEmpty(profile)) {
            log.info("Arix profile is not found for phone: {}", phone);
            return;
        }

        // Claim token
        getUser(phone, profile)
                .onSuccess((result) -> claim(phone, result))
                .onFailure((err) -> log.error("Failed to claim Arix token for phone: {}", phone));
    }

    @Override
    public void claim(String phone, ArixProfile profile) {
        log.info("Claiming Arix token for phone: {} with profile: {}", phone, profile);

        // Check if claimed time is reached
        var currentTimestamp = System.currentTimeMillis();
        if (profile.getClaimedAt() > currentTimestamp) {
            log.info("Claimed time ({}) is not reached for phone: {}", profile.getClaimedAt(), phone);
            return;
        }

        var header = getHeaders();
        ClientUtil.getWebClient(vertx, profile)
                .postAbs(HOST + "/claim?id=" + profile.getQueryId())
                .putHeaders(header)
                .send()
                .onSuccess((res) -> {
                    if (!StatusCode.SUCCESS.equals(res.statusCode())) {
                        log.error("Failed to claim Arix token for phone: {}, status code: {}", phone, res.statusCode());
                        return;
                    }

                    var body = res.bodyAsJsonObject();
                    log.info("Arix token claimed for phone {}: {}", phone, body);
                    profiles.put(phone, appendProfile(profile, body));
                })
                .onFailure((err) -> {
                    log.error("Failed to claim Arix token for phone: {}", phone, err);
                });
    }

    @Override
    public Future<ArixProfile> getUser(String phone, ArixProfile profile) {
        log.info("Getting Arix user for phone: {} with profile: {}", phone, profile);

        var promise = Promise.<ArixProfile>promise();

        if (profile.getClaimedAt() != 0) {
            promise.complete(profile);
            return promise.future();
        }

        var headers = getHeaders();
        ClientUtil.getWebClient(vertx, profile)
                .getAbs(HOST + "/user?id=" + profile.getQueryId())
                .putHeaders(headers)
                .send()
                .onSuccess((res) -> {
                    if (!StatusCode.SUCCESS.equals(res.statusCode())) {
                        throw new UnknownException("Failed to get Arix user for phone: " + phone + ", status code: " + res.statusCode());
                    }

                    var body = res.bodyAsJsonObject();
                    log.info("Arix user for phone {}: {}", phone, body);
                    profiles.put(phone, appendProfile(profile, body));

                    promise.complete(profile);
                })
                .onFailure((err) -> {
                    log.error("Failed to get Arix user for phone: {}", phone, err);
                    promise.fail(err);
                });

        return promise.future();
    }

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

    private ArixProfile appendProfile(ArixProfile profile, JsonObject body) {
        var lastClaim = body.getLong("last_claim");
        var claimedAt = (lastClaim * 1000) + Duration.ofHours(6).toMillis();
        profile.setClaimedAt(claimedAt);

        var id = body.getString("id");
        profile.setId(id);

        var firstName = body.getString("first_name");
        profile.setFirstName(firstName);

        return profile;
    }
}
