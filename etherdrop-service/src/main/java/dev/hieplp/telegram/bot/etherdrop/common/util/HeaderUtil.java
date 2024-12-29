package dev.hieplp.telegram.bot.etherdrop.common.util;

import dev.hieplp.telegram.bot.etherdrop.common.model.Profile;
import io.vertx.core.MultiMap;
import io.vertx.core.json.JsonObject;

public class HeaderUtil {
    public static MultiMap getHeaders() {
        return MultiMap.caseInsensitiveMultiMap()
                .add("host", "api.miniapp.dropstab.com")
                .add("connection", "keep-alive")
                .add("accept", "application/json, text/plain, */*")
                .add("user-agent", "Mozilla/5.0 (Linux; Android 10; Redmi 4A / 5A Build/QQ3A.200805.001; wv) AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0 Chrome/86.0.4240.185 Mobile Safari/537.36")
                .add("content-type", "application/json")
                .add("origin", "https://miniapp.dropstab.com")
                .add("x-requested-with", "tw.nekomimi.nekogram")
                .add("sec-fetch-site", "same-site")
                .add("sec-fetch-mode", "cors")
                .add("sec-fetch-dest", "empty")
                .add("referer", "https://miniapp.dropstab.com/")
                .add("accept-language", "en,en-US;q=0.9")
                ;
    }

    public static MultiMap getHeaders(JsonObject payload) {
        final var headers = HeaderUtil.getHeaders();
        headers.add("Content-Length", String.valueOf(payload.encode().length()));
        return headers;
    }

    public static MultiMap getHeaders(Profile profile, JsonObject payload) {
        final var headers = HeaderUtil.getHeaders(payload);
        return HeaderUtil.getAuthHeaders(headers, profile);
    }

    public static MultiMap getHeaders(Profile profile) {
        final var headers = HeaderUtil.getHeaders();
        return HeaderUtil.getAuthHeaders(headers, profile);
    }

    private static MultiMap getAuthHeaders(MultiMap headers, Profile profile) {
        headers.add("X-Tg-Data", profile.getQueryId());
        if (profile.getAccessToken() != null) {
            headers.add("Authorization", "Bearer " + profile.getAccessToken());
        }
        return headers;
    }
}
