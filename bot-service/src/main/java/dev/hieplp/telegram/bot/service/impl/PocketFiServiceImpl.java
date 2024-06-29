package dev.hieplp.telegram.bot.service.impl;

import dev.hieplp.telegram.bot.common.constant.StatusCode;
import dev.hieplp.telegram.bot.common.exception.UnknownException;
import dev.hieplp.telegram.bot.common.model.PocketFiProfile;
import dev.hieplp.telegram.bot.common.util.ClientUtil;
import dev.hieplp.telegram.bot.service.PocketFiService;
import io.vertx.core.Future;
import io.vertx.core.MultiMap;
import io.vertx.core.Promise;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class PocketFiServiceImpl implements PocketFiService {

    private static final String HOST = "https://bot.pocketfi.org/mining";

    private static final String HEADER_TELEGRAM_RAW_DATA = "telegramRawData";

    private static final Map<String, PocketFiProfile> profiles = new ConcurrentHashMap<>();

    private final Vertx vertx;

    public PocketFiServiceImpl(Vertx vertx) {
        this.vertx = vertx;
    }

    @Override
    public void register(List<PocketFiProfile> pocketFiProfiles) {
        log.info("Registering PocketFi profiles: {}", pocketFiProfiles);
        pocketFiProfiles.forEach(profile -> profiles.put(profile.getPhone(), profile));
    }

    @Override
    public void claim(String phone) {
        log.info("Claiming mining for phone: {}", phone);

        var profile = profiles.get(phone);

        // There is no profile for this phone
        if (profile == null) {
            log.info("PocketFi profile not found for phone: {}", phone);
            return;
        }

        getUserMining(phone, profile)
                .onSuccess((result) -> claim(phone, result))
                .onFailure((err) -> log.error("Failed to claim mining for phone: {}", phone));
    }

    @Override
    public void claim(String phone, PocketFiProfile profile) {
        log.info("Claiming mining for phone: {} with profile: {}", phone, profile);

        // Check if claimed time is reached
        var currentTimestamp = System.currentTimeMillis();
        if (profile.getClaimedAt() > currentTimestamp) {
            log.info("Claimed time ({}) is not reached for phone: {}", profile.getClaimedAt(), phone);
            return;
        }

        var headers = getHeaders();
        headers.add(HEADER_TELEGRAM_RAW_DATA, profile.getQueryId());

        ClientUtil.getWebClient(vertx, profile)
                .postAbs(HOST + "/claimMining")
                .putHeaders(headers)
                .send()
                .onSuccess((res) -> {
                    if (!StatusCode.SUCCESS.equals(res.statusCode())) {
                        throw new UnknownException("Unknown error when claim mining");
                    }

                    log.info("Claim mining response: {}", res.bodyAsString());
                    profile.setClaimedAt(getClaimedAt(res.bodyAsJsonObject()));
                    profiles.put(phone, profile);
                })
                .onFailure((e) -> {
                    log.error("Error when claim mining: {}", e.getMessage());
                });
    }

    @Override
    public Future<PocketFiProfile> getUserMining(String phone, PocketFiProfile profile) {
        log.info("Get user mining for phone: {} with profile: {}", phone, profile);

        var promise = Promise.<PocketFiProfile>promise();

        var headers = getHeaders();
        headers.add(HEADER_TELEGRAM_RAW_DATA, profile.getQueryId());

        ClientUtil.getWebClient(vertx, profile)
                .getAbs(HOST + "/getUserMining")
                .putHeaders(headers)
                .send()
                .onSuccess((res) -> {
                    if (!StatusCode.SUCCESS.equals(res.statusCode())) {
                        throw new UnknownException("Unknown error when get user mining information");
                    }

                    var body = res.bodyAsJsonObject();
                    log.info("User mining information: {}", body);
                    profile.setClaimedAt(getClaimedAt(body));
                    profiles.put(phone, profile);

                    promise.complete(profile);
                })
                .onFailure((e) -> {
                    log.error("Error when user mining information: {}", e.getMessage());
                    promise.fail(e);
                });

        return promise.future();
    }

    private MultiMap getHeaders() {
        final var headers = MultiMap.caseInsensitiveMultiMap();
        headers.add("Accept", "*/*");
        headers.add("Accept-Language", "en-US,en;q=0.9");
        headers.add("Connection", "keep-alive");
        headers.add("Host", "bot.pocketfi.org");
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

    private Long getClaimedAt(JsonObject body) {
        var claimedAt = body
                .getJsonObject("userMining")
                .getLong("dttmClaimDeadline");

        // Should claim 60 minutes before the deadline
        return claimedAt - Duration.ofMinutes(60).toMillis();
    }
}
