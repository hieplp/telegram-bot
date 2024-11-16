package dev.hieplp.telegram.bot.cryptorank.common.util;

import dev.hieplp.telegram.bot.cryptorank.common.model.Profile;
import io.vertx.core.MultiMap;
import io.vertx.core.json.JsonObject;

public class HeaderUtil {
    public static MultiMap getHeaders() {
        return MultiMap.caseInsensitiveMultiMap()
//                .add("Accept", "application/json, text/plain, */*")
                .add("user-agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36")
                .add("Origin", "https://tma.cryptorank.io")
                .add("Referer", "https://tma.cryptorank.io/")
//                .add("Content-Type", "application/json;charset=UTF-8")
                ;
    }

    public static MultiMap getHeaders(JsonObject payload) {
        final var headers = HeaderUtil.getHeaders();
        headers.add("Content-Length", String.valueOf(payload.encode().length()));
        return headers;
    }

    public static MultiMap getHeaders(Profile profile, JsonObject payload) {
        final var headers = HeaderUtil.getHeaders(payload);
        headers.add("Authorization", profile.getAccessToken());
        return headers;
    }

    public static MultiMap getHeaders(Profile profile) {
        final var headers = HeaderUtil.getHeaders();
        headers.add("Authorization", profile.getAccessToken());
        return headers;
    }
}
