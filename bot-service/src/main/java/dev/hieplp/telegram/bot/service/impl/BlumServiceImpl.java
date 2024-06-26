package dev.hieplp.telegram.bot.service.impl;

import dev.hieplp.telegram.bot.common.model.BlumProfile;
import dev.hieplp.telegram.bot.common.model.TokenModel;
import dev.hieplp.telegram.bot.payload.blum.RenewAccessTokenReq;
import dev.hieplp.telegram.bot.service.BlumService;
import io.vertx.core.MultiMap;
import io.vertx.core.Vertx;
import io.vertx.ext.web.client.WebClient;
import io.vertx.ext.web.client.WebClientOptions;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;

@Slf4j
public class BlumServiceImpl implements BlumService {

    private static final String GATEWAY_HOST = "https://game-domain.blum.codes/api/v1";

    private final Vertx vertx;

    public BlumServiceImpl(Vertx vertx) {
        this.vertx = vertx;
    }

    @Override
    public TokenModel renewAccessToken(BlumProfile profile) {
        log.info("Renew access token for profile: {}", profile);

        final var request = RenewAccessTokenReq.builder()
                .query(profile.getQueryId())
                .build();

        getWebClient(profile)
                .post(GATEWAY_HOST + "/auth/provider/PROVIDER_TELEGRAM_MINI_APP")
                .putHeaders(getHeaders(request.toJson()))
                .sendJson(request)
                .onSuccess((response) -> {
                    log.info("Response: {}", response.bodyAsString());
                });

        return TokenModel.builder()
                .token("new_token")
                .build();
    }

    private MultiMap getHeaders(String content) {
        final var headers = getHeaders();
        headers.add("content-length", String.valueOf(content.length()));
        return headers;
    }

    private MultiMap getHeaders() {
        final var headers = MultiMap.caseInsensitiveMultiMap();
        headers.add("accept", "application/json, text/plain, */*");
        headers.add("user-agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/125.0.0.0 Safari/537.36 Edg/125.0.0.0");
        headers.add("content-type", "application/json");
        headers.add("origin", "https://telegram.blum.codes");
        headers.add("x-requested-with", "org.telegram.messenger");
        headers.add("sec-fetch-site", "same-site");
        headers.add("sec-fetch-mode", "cors");
        headers.add("sec-fetch-dest", "empty");
        headers.add("referer", "https://telegram.blum.codes/");
        headers.add("accept-encoding", "gzip, deflate");
        headers.add("accept-language", "en,en-US;q=0.9");
        return headers;
    }

    private WebClient getWebClient(BlumProfile profile) {
        var webClientOptions = new WebClientOptions();
        webClientOptions.setUserAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/125.0.0.0 Safari/537.36 Edg/125.0.0.0");
        if (ObjectUtils.isNotEmpty(profile.getProxy())) {
            webClientOptions.setProxyOptions(profile.getProxy().toProxyOptions());
        }
        return WebClient.create(vertx, webClientOptions);
    }

}
