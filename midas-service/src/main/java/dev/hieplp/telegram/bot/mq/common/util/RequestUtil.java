package dev.hieplp.telegram.bot.mq.common.util;

import dev.hieplp.telegram.bot.mq.common.model.Profile;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;


public class RequestUtil {

    public static JsonObject getAuthReq(Profile profile) {
        var req = new JsonObject();
        req.put("uid", profile.getTgId());
        return req;
    }

    public static JsonObject toData(Buffer buffer) {
        return new JsonObject(buffer).getJsonObject("data");
    }

    public static JsonArray toArray(Buffer buffer) {
        return new JsonArray(buffer);
    }
}
