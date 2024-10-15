package dev.hieplp.telegram.bot.pitchtalk.common.util;

import dev.hieplp.telegram.bot.pitchtalk.common.model.Profile;
import io.vertx.core.MultiMap;
import io.vertx.core.json.JsonObject;

public class HeaderUtil {
    public static MultiMap getHeaders() {
        return MultiMap.caseInsensitiveMultiMap()
                .add("Content-Type", "application/json")
                .add("origin", "https://webapp.pitchtalk.app")
                .add("referer", "https://webapp.pitchtalk.app/")
                ;
    }

    public static MultiMap getHeaders(JsonObject payload) {
        final var headers = HeaderUtil.getHeaders();
        headers.add("Content-Length", String.valueOf(payload.encode().length()));
        return headers;
    }

    public static MultiMap getHeaders(Profile profile, JsonObject payload) {
        final var headers = HeaderUtil.getHeaders(payload);
        headers.add("Authorization", "Bearer " + profile.getAccessToken());
        return headers;
    }

    public static MultiMap getHeaders(Profile profile) {
        final var headers = HeaderUtil.getHeaders();
        headers.add("Authorization", "Bearer " + profile.getAccessToken());
        return headers;
    }
}
