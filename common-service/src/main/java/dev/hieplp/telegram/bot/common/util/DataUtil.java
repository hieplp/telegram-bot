package dev.hieplp.telegram.bot.common.util;

import io.vertx.core.json.JsonObject;

public class DataUtil {
    public static <T> T nvl(T value, T defaultValue) {
        return value == null ? defaultValue : value;
    }

    public static <T> T nvl(JsonObject json, String key, T defaultValue) {
        @SuppressWarnings("unchecked")
        var value = (T) json.getValue(key, defaultValue);
        return nvl(value, defaultValue);
    }
}
