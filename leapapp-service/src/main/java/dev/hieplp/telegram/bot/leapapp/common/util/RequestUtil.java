package dev.hieplp.telegram.bot.leapapp.common.util;

import io.vertx.core.MultiMap;

public class RequestUtil {

    public static MultiMap getHeaders() {
        return MultiMap.caseInsensitiveMultiMap()
                .add("Content-Type", "application/json")
                .add("origin", "https://webapp.leapapp.app")
                .add("referer", "https://webapp.leapapp.app/")
                ;
    }
}
