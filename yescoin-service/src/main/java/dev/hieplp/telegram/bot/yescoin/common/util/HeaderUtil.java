package dev.hieplp.telegram.bot.yescoin.common.util;

import dev.hieplp.telegram.bot.yescoin.common.model.Profile;
import io.vertx.core.MultiMap;
import io.vertx.core.json.JsonObject;

public class HeaderUtil {
    public static MultiMap getHeaders() {
        return MultiMap.caseInsensitiveMultiMap()
                .add("accept", "application/json, text/plain, */*")
                .add("content-type", "application/json")
                .add("accept-language", "en-US,en;q=0.9")
                .add("priority", "u=1, i")
                .add("origin", "https://www.yescoin.gold")
                .add("referer", "https://www.yescoin.gold/")
                .add("sec-ch-ua", "\"Google Chrome\";v=\"125\", \"Chromium\";v=\"125\", \"Not.A/Brand\";v=\"24\"")
                .add("sec-ch-ua-mobile", "?0")
                .add("sec-ch-ua-platform", "\"Linux\"")
                .add("sec-fetch-dest", "empty")
                .add("sec-fetch-mode", "cors")
                .add("sec-fetch-site", "same-origin")
                .add("user-agent", "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/125.0.0.0 Safari/537.36")
                ;
    }

    public static MultiMap getHeaders(JsonObject payload) {
        final var headers = HeaderUtil.getHeaders();
        headers.add("Content-Length", String.valueOf(payload.encode().length()));
        return headers;
    }

    public static MultiMap getHeaders(Profile profile, JsonObject payload) {
        final var headers = HeaderUtil.getHeaders(payload);
        headers.add("Token", profile.getAccessToken());
        return headers;
    }

    public static MultiMap getHeaders(Profile profile) {
        final var headers = HeaderUtil.getHeaders();
        headers.add("Token", profile.getAccessToken());
        return headers;
    }
}
