package dev.hieplp.telegram.bot.common.util;

import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.List;

public class JsonUtil {
    public static <T> List<T> fromJsonArray(JsonArray jsonArray, Class<T> clazz) {
        return jsonArray.stream()
                .map(json -> ((JsonObject) json).mapTo(clazz))
                .toList();
    }
}
