package dev.hieplp.telegram.bot.service.impl;

import dev.hieplp.telegram.bot.common.constant.StatusCode;
import dev.hieplp.telegram.bot.common.exception.UnknownException;
import dev.hieplp.telegram.bot.common.model.TimeFarmProfile;
import dev.hieplp.telegram.bot.common.util.ClientUtil;
import dev.hieplp.telegram.bot.common.util.RandomUserAgent;
import dev.hieplp.telegram.bot.service.TimeFarmService;
import io.vertx.core.Future;
import io.vertx.core.MultiMap;
import io.vertx.core.Promise;
import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class TimeFarmServiceImpl implements TimeFarmService {

    private static final String HOST = "https://tg-bot-tap.laborx.io/api/v1";

    private static final Map<String, TimeFarmProfile> profiles = new ConcurrentHashMap<>();

    private final Vertx vertx;

    public TimeFarmServiceImpl(Vertx vertx) {
        this.vertx = vertx;
    }

    @Override
    public void register(List<TimeFarmProfile> timeFarmProfiles) {
        log.info("Registering TimeFarm profiles: {}", timeFarmProfiles);
        timeFarmProfiles.forEach(profile -> profiles.put(profile.getPhone(), profile));
    }

    @Override
    public void claim(String phone) {
        log.info("Claiming TimeFarm for phone: {}", phone);

        var profile = profiles.get(phone);

        if (ObjectUtils.isEmpty(profile)) {
            log.error("Profile not found for phone: {}", phone);
            return;
        }

        getToken(phone, profile)
                .onSuccess((res) -> {
                    log.info("Token: {}", res);
                })
                .onFailure((err) -> {
                    log.error("Failed to claim TimeFarm for phone: {}", phone, err);
                });
    }

    @Override
    public Future<TimeFarmProfile> getToken(String phone, TimeFarmProfile profile) {
        log.info("Getting token for phone: {}", phone);

        var promise = Promise.<TimeFarmProfile>promise();

        var headers = getHeaders();

        ClientUtil.getWebClient(vertx, profile)
                .post(HOST + "/auth/validate-init")
                .putHeaders(headers)
                .sendBuffer(Buffer.buffer(profile.getQueryId()))
                .onSuccess((res) -> {
                    if (!StatusCode.SUCCESS.equals(res.statusCode())) {
                        throw new UnknownException("Failed to get TimeFarm token for phone: " + phone);
                    }

                    log.info("Response: {}", res.bodyAsString());

                    promise.complete(profile);
                })
                .onFailure((err) -> {
                    log.error("Failed to get TimeFarm token for phone: {}", phone, err);
                    promise.fail(err);
                });

        return promise.future();
    }

    private MultiMap getHeaders() {
        final var headers = MultiMap.caseInsensitiveMultiMap();
        headers.add("Host", "tg-bot-tap.laborx.io");
        headers.add("Connection", "keep-alive");
        headers.add("User-Agent", "");
        headers.add("Content-Type", "text/plain;charset=UTF-8");
        headers.add("Accept", "*/*");
        headers.add("Origin", "https://tg-tap-miniapp.laborx.io");
        headers.add("X-Requested-With", "org.telegram.messenger");
        headers.add("Sec-Fetch-Site", "same-site");
        headers.add("Sec-Fetch-Mode", "cors");
        headers.add("Sec-Fetch-Dest", "empty");
        headers.add("Referer", "https://tg-tap-miniapp.laborx.io/");
        headers.add("Accept-Encoding", "gzip, deflate");
        headers.add("Accept-Language", "en,en-US;q=0.9");
        headers.add("User-Agent", RandomUserAgent.getRandomUserAgent());
        return headers;
    }
}
