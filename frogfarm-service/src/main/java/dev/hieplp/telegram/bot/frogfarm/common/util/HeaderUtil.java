package dev.hieplp.telegram.bot.frogfarm.common.util;

import dev.hieplp.telegram.bot.frogfarm.common.model.Profile;
import io.vertx.core.MultiMap;
import io.vertx.core.json.JsonObject;

public class HeaderUtil {
    public static MultiMap getHeaders() {
        return MultiMap.caseInsensitiveMultiMap()
                .add("Content-Type", "application/json")
                .add("origin", "https://web.frogfarm.site")
                .add("referer", "https://web.frogfarm.site/")
                ;
    }

    public static MultiMap getHeaders(JsonObject payload) {
        final var headers = HeaderUtil.getHeaders();
        headers.add("Content-Length", String.valueOf(payload.encode().length()));
        return headers;
    }

    public static MultiMap getHeaders(Profile profile, JsonObject payload) {
        final var headers = HeaderUtil.getHeaders(payload);
        headers.add("init-data", profile.getQueryId());
        return headers;
    }

    public static MultiMap getHeaders(Profile profile) {
        final var headers = HeaderUtil.getHeaders();
        headers.add("init-data", profile.getQueryId());
        return headers;
    }
}
