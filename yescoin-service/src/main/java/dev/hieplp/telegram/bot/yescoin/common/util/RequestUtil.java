package dev.hieplp.telegram.bot.yescoin.common.util;

import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;


public class RequestUtil {

    public static JsonObject toData(Buffer buffer) {
        return new JsonObject(buffer).getJsonObject("data");
    }

    public static JsonArray toArray(Buffer buffer) {
        return new JsonArray(buffer);
    }
}
