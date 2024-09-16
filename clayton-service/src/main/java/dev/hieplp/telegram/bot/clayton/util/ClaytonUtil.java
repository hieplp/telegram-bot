package dev.hieplp.telegram.bot.clayton.util;


import dev.hieplp.telegram.bot.clayton.config.Profile;
import io.vertx.core.MultiMap;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

public class ClaytonUtil {
    public static MultiMap getHeaders() {
        final var headers = MultiMap.caseInsensitiveMultiMap()
                .add("Accept", "application/json, text/plain, */*")
                .add("user-agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36")
                .add("Origin", "https://tonclayton.fun")
                .add("Referer", "https://tonclayton.fun/")
                .add("Content-Type", "application/json;charset=UTF-8");
        return headers;
    }

    public static MultiMap getHeaders(String content) {
        final var headers = ClaytonUtil.getHeaders();
        headers.add("content-length", String.valueOf(content.length()));
        return headers;
    }

    public static MultiMap getHeaders(JsonObject content) {
        final var headers = ClaytonUtil.getHeaders();
        headers.add("content-length", String.valueOf(content.encode().length()));
        return headers;
    }

    public static MultiMap getHeaders(Profile profile) {
        final var headers = ClaytonUtil.getHeaders();
        headers.add("Init-Data", profile.getQueryId());
        return headers;
    }

    public static MultiMap getHeaders(Profile profile, JsonObject content) {
        final var headers = ClaytonUtil.getHeaders(profile);
        headers.add("content-length", String.valueOf(content.encode().length()));
        return headers;
    }

    public static JsonObject toData(Buffer buffer) {
        return new JsonObject(buffer);
    }

    public static JsonArray toDataArray(Buffer buffer) {
        return new JsonArray(buffer);
    }

}
