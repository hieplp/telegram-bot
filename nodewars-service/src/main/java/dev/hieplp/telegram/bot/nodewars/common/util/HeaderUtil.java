package dev.hieplp.telegram.bot.nodewars.common.util;

import dev.hieplp.telegram.bot.nodewars.common.model.Profile;
import io.vertx.core.MultiMap;
import io.vertx.core.json.JsonObject;

public class HeaderUtil {
    public static MultiMap getHeaders() {
        return MultiMap.caseInsensitiveMultiMap()
                .add("accept", "application/json, text/plain, */*")
                .add("user-agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/125.0.0.0 Safari/537.36 Edg/125.0.0.0")
                .add("content-type", "application/json")
                .add("origin", "https://telegram.nodewars.codes")
                .add("x-requested-with", "org.telegram.messenger")
                .add("sec-fetch-site", "same-site")
                .add("sec-fetch-mode", "cors")
                .add("sec-fetch-dest", "empty")
                .add("referer", "https://telegram.nodewars.codes/")
                .add("accept-encoding", "gzip, deflate")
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
        headers.add("Authorization", "Bearer " + profile.getAccessToken());
        return headers;
    }

    public static MultiMap getHeaders(Profile profile) {
        final var headers = HeaderUtil.getHeaders();
        headers.add("Authorization", "Bearer " + profile.getAccessToken());
        return headers;
    }
}
