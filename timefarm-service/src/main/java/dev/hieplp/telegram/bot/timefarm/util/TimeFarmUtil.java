package dev.hieplp.telegram.bot.timefarm.util;


import dev.hieplp.telegram.bot.common.util.RandomUserAgent;
import dev.hieplp.telegram.bot.timefarm.config.Profile;
import io.vertx.core.MultiMap;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

public class TimeFarmUtil {
    public static MultiMap getHeaders() {
        final var headers = MultiMap.caseInsensitiveMultiMap();
        headers.add("Host", "tg-bot-tap.laborx.io");
        headers.add("Connection", "keep-alive");
        headers.add("Content-Type", "application/json");
        headers.add("Accept", "*/*");
        headers.add("Accept-Language", "en,en-US;q=0.9");
        headers.add("Origin", "https://tg-tap-miniapp.laborx.io");
        headers.add("X-Requested-With", "org.telegram.messenger");
        headers.add("Sec-Fetch-Site", "same-site");
        headers.add("Sec-Fetch-Mode", "cors");
        headers.add("Sec-Fetch-Dest", "empty");
        headers.add("Sec-ch-ua", "\"Google Chrome\";v=\"89\", \"Chromium\";v=\"89\", \";Not A Brand\";v=\"99\"");
        headers.add("Sec-ch-ua-mobile", "?0");
        headers.add("Sec-ch-ua-platform", "\"Windows\"");
        headers.add("Referer", "https://tg-tap-miniapp.laborx.io/");
        headers.add("priority", "u=1, i");
        headers.add("User-Agent", RandomUserAgent.getRandomUserAgent());
        return headers;
    }

    public static MultiMap getHeaders(String content) {
        final var headers = TimeFarmUtil.getHeaders();
        headers.add("content-length", String.valueOf(content.length()));
        return headers;
    }

    public static MultiMap getHeaders(JsonObject content) {
        final var headers = TimeFarmUtil.getHeaders();
        headers.add("content-length", String.valueOf(content.encode().length()));
        return headers;
    }

    public static MultiMap getHeaders(Profile profile) {
        final var headers = TimeFarmUtil.getHeaders();
        headers.add("authorization", "Bearer " + profile.getAccessToken());
        return headers;
    }

    public static MultiMap getHeaders(Profile profile, JsonObject content) {
        final var headers = TimeFarmUtil.getHeaders(profile);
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
