package dev.hieplp.telegram.bot.taman.util;


import dev.hieplp.telegram.bot.taman.config.Profile;
import io.vertx.core.MultiMap;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

public class TamanUtil {
    public static MultiMap getHeaders() {
        final var headers = MultiMap.caseInsensitiveMultiMap();
        headers
                .add("accept", "application/json, text/plain, */*")
                .add("content-type", "application/json")
                .add("accept-language", "en-US,en;q=0.9")
                .add("priority", "u=1, i")
                .add("origin", "https://taman.fun")
                .add("referer", "https://taman.fun/")
                .add("sec-ch-ua", "\"Google Chrome\";v=\"125\", \"Chromium\";v=\"125\", \"Not.A/Brand\";v=\"24\"")
                .add("sec-ch-ua-mobile", "?0")
                .add("sec-ch-ua-platform", "\"Linux\"")
                .add("sec-fetch-dest", "empty")
                .add("sec-fetch-mode", "cors")
                .add("sec-fetch-site", "same-origin")
                .add("user-agent", "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/125.0.0.0 Safari/537.36");
        return headers;
    }

    public static MultiMap getHeaders(String content) {
        final var headers = TamanUtil.getHeaders();
        headers.add("content-length", String.valueOf(content.length()));
        return headers;
    }

    public static MultiMap getHeaders(JsonObject content) {
        final var headers = TamanUtil.getHeaders();
        headers.add("content-length", String.valueOf(content.encode().length()));
        return headers;
    }

    public static MultiMap getHeaders(Profile profile) {
        final var headers = TamanUtil.getHeaders();
        headers.add("wallet", profile.getQueryId());
        return headers;
    }

    public static MultiMap getHeaders(Profile profile, JsonObject content) {
        final var headers = TamanUtil.getHeaders(profile);
        headers.add("content-length", String.valueOf(content.encode().length()));
        return headers;
    }

    public static JsonObject toData(Buffer buffer) {
        return new JsonObject(buffer).getJsonObject("data");
    }

    public static Integer toDataInt(Buffer buffer) {
        return new JsonObject(buffer).getInteger("data");
    }

    public static JsonArray toDataArray(Buffer buffer) {
        return new JsonObject(buffer).getJsonArray("data");
    }

}
