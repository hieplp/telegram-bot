package dev.hieplp.telegram.bot.freedogs.util;


import dev.hieplp.telegram.bot.freedogs.config.Profile;
import io.vertx.core.MultiMap;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class FreeDogsUtil {
    public static MultiMap getHeaders() {
        return MultiMap.caseInsensitiveMultiMap()
                .add("Accept", "application/x-www-form-urlencoded; charset=UTF-8")
                .add("user-agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36")
                .add("Origin", "https://app.freedogs.bot")
                .add("Referer", "https://app.freedogs.bot/")
                .add("Content-Type", "application/json;charset=UTF-8");
    }

    public static MultiMap getHeaders(String content) {
        final var headers = FreeDogsUtil.getHeaders();
        headers.add("content-length", String.valueOf(content.length()));
        return headers;
    }

    public static MultiMap getHeaders(JsonObject content) {
        final var headers = FreeDogsUtil.getHeaders();
        headers.add("content-length", String.valueOf(content.encode().length()));
        return headers;
    }

    public static MultiMap getHeaders(Profile profile) {
        final var headers = FreeDogsUtil.getHeaders();
        headers.add("authorization", profile.getAccessToken());
        return headers;
    }

    public static MultiMap getHeaders(Profile profile, JsonObject content) {
        final var headers = FreeDogsUtil.getHeaders(profile);
        headers.add("content-length", String.valueOf(content.encode().length()));
        return headers;
    }

    public static JsonObject toData(Buffer buffer) {
        return new JsonObject(buffer).getJsonObject("data");
    }

    public static JsonArray toDataArray(Buffer buffer) {
        return new JsonArray(buffer);
    }

    public static String getHash(int collectAmount, int collectSeqNo) {
        String staticString = "7be2a16a82054ee58398c5edb7ac4a5a";
        String combined = collectAmount + String.valueOf(collectSeqNo) + staticString;
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashBytes = md.digest(combined.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }


}
