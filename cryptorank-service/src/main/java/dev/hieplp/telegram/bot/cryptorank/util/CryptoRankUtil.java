package dev.hieplp.telegram.bot.cryptorank.util;


import dev.hieplp.telegram.bot.common.util.TelegramUtil;
import dev.hieplp.telegram.bot.cryptorank.config.Profile;
import io.vertx.core.MultiMap;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.util.Base64;

public class CryptoRankUtil {
    public static MultiMap getHeaders() {
        return MultiMap.caseInsensitiveMultiMap()
                .add("Accept", "application/json, text/plain, */*")
                .add("user-agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36")
                .add("Origin", "https://tma.cryptorank.io")
                .add("Referer", "https://tma.cryptorank.io/")
                .add("Content-Type", "application/json;charset=UTF-8");
    }

    public static MultiMap getHeaders(String content) {
        final var headers = CryptoRankUtil.getHeaders();
        headers.add("content-length", String.valueOf(content.length()));
        return headers;
    }

    public static MultiMap getHeaders(JsonObject content) {
        final var headers = CryptoRankUtil.getHeaders();
        headers.add("content-length", String.valueOf(content.encode().length()));
        return headers;
    }

    public static MultiMap getHeaders(Profile profile) {
        final var headers = CryptoRankUtil.getHeaders();
        headers.add("Authorization", profile.getAccessToken());
        return headers;
    }

    public static MultiMap getHeaders(Profile profile, JsonObject content) {
        final var headers = CryptoRankUtil.getHeaders(profile);
        headers.add("content-length", String.valueOf(content.encode().length()));
        return headers;
    }

    public static String getJwt(String queryId) {
        // Convert the data object to a JSON string
        var jsonObject = TelegramUtil.parseQueryIdIntoJs(queryId);
        var jsonStr = jsonObject.toString();

        // Encode the JSON string to UTF-8 bytes
        byte[] utf8Bytes = jsonStr.getBytes(java.nio.charset.StandardCharsets.UTF_8);

        //
        return Base64.getEncoder().encodeToString(utf8Bytes);
    }

    public static JsonObject toData(Buffer buffer) {
        return new JsonObject(buffer);
    }

    public static JsonArray toDataArray(Buffer buffer) {
        return new JsonArray(buffer);
    }

}
