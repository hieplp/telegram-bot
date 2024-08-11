package dev.hieplp.telegram.bot.common.util;

import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.List;

public class JsonUtil {
    public static <T> List<T> fromJsonArray(JsonArray array, Class<T> clazz) {
        return array.stream()
                .map(json -> ((JsonObject) json).mapTo(clazz))
                .toList();
    }

    public static <T> T fromJson(String json, Class<T> clazz) {
        return new JsonObject(json).mapTo(clazz);
    }

    public static <T> JsonArray toJsonArray(List<T> list) {
        return new JsonArray(list);
    }
}
