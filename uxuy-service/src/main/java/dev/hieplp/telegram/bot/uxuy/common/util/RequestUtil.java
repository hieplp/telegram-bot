package dev.hieplp.telegram.bot.uxuy.common.util;

import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;


public class RequestUtil {

    public static JsonObject getPayload(String method, long id, Object... params) {
        JsonObject payload = new JsonObject();
        payload.put("jsonrpc", "2.0");
        payload.put("method", method);
        payload.put("id", id);
        if (params != null && params.length > 0) {
            JsonArray array = new JsonArray();
            for (var param : params) {
                array.add(param);
            }
            payload.put("params", array);
        }
        return payload;
    }

    public static JsonObject toData(Buffer buffer) {
        return new JsonObject(buffer);
    }

    public static JsonArray toArray(Buffer buffer) {
        return new JsonArray(buffer);
    }
}
