package dev.hieplp.telegram.bot.blum.common.util;

import io.vertx.core.MultiMap;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;


public class RequestUtil {

    public static MultiMap getHeaders() {
        return MultiMap.caseInsensitiveMultiMap()
                .add("Content-Type", "application/json")
                .add("origin", "https://webapp.blum.app")
                .add("referer", "https://webapp.blum.app/")
                ;
    }

    public static JsonObject toData(Buffer buffer) {
        return new JsonObject(buffer);
    }

    public static JsonArray toArray(Buffer buffer) {
        return new JsonArray(buffer);
    }
}
