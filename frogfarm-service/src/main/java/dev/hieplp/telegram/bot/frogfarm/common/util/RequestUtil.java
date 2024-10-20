package dev.hieplp.telegram.bot.frogfarm.common.util;

import io.vertx.core.MultiMap;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;


public class RequestUtil {

    public static MultiMap getHeaders() {
        return MultiMap.caseInsensitiveMultiMap()
                .add("Content-Type", "application/json")
                .add("origin", "https://webapp.frogfarm.app")
                .add("referer", "https://webapp.frogfarm.app/")
                ;
    }

    public static JsonObject toData(Buffer buffer) {
        return buffer.toJsonObject().getJsonObject("data");
    }

    public static JsonArray toArray(Buffer buffer) {
        return buffer.toJsonObject().getJsonArray("data");
    }
}
