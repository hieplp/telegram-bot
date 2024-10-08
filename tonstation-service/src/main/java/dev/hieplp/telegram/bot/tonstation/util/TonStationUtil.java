package dev.hieplp.telegram.bot.tonstation.util;


import dev.hieplp.telegram.bot.tonstation.config.Profile;
import io.vertx.core.MultiMap;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class TonStationUtil {
    public static MultiMap getHeaders() {
        return MultiMap.caseInsensitiveMultiMap()
                .add("Accept", "application/json, text/plain, */*")
                .add("user-agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36")
                .add("Origin", "https://tonstation.app")
                .add("Referer", "https://tonstation.app/")
                .add("Content-Type", "application/json;charset=UTF-8")
                ;
    }

    public static MultiMap getHeaders(String content) {
        final var headers = TonStationUtil.getHeaders();
        headers.add("content-length", String.valueOf(content.length()));
        return headers;
    }

    public static MultiMap getHeaders(JsonObject content) {
        final var headers = TonStationUtil.getHeaders();
        headers.add("content-length", String.valueOf(content.encode().length()));
        return headers;
    }

    public static MultiMap getHeaders(Profile profile) {
        final var headers = TonStationUtil.getHeaders();
        headers.add("Authorization", "Bearer " + profile.getRefreshToken());
        return headers;
    }

    public static MultiMap getHeaders(Profile profile, JsonObject content) {
        final var headers = TonStationUtil.getHeaders(profile);
        headers.add("content-length", String.valueOf(content.encode().length()));
        return headers;
    }

    public static JsonObject toData(Buffer buffer) {
        return new JsonObject(buffer).getJsonObject("data");
    }

    public static JsonArray toDataArray(Buffer buffer) {
        return new JsonObject(buffer).getJsonArray("data");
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
