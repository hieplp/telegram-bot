package dev.hieplp.telegram.bot.pitchtalk.common.util;

import io.vertx.core.MultiMap;

public class RequestUtil {

    public static MultiMap getHeaders() {
        return MultiMap.caseInsensitiveMultiMap()
                .add("Content-Type", "application/json")
                .add("origin", "https://webapp.pitchtalk.app")
                .add("referer", "https://webapp.pitchtalk.app/")
                ;
    }
}
