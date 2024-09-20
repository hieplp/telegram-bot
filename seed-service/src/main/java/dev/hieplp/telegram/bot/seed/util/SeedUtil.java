package dev.hieplp.telegram.bot.seed.util;


import dev.hieplp.telegram.bot.seed.config.Profile;
import io.vertx.core.MultiMap;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.time.Duration;

public class SeedUtil {
    public static MultiMap getHeaders() {
        return MultiMap.caseInsensitiveMultiMap()
                .add("Accept", "application/json, text/plain, */*")
                .add("user-agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36")
                .add("Origin", "https://cf.seeddao.org")
                .add("Referer", "https://cf.seeddao.org/")
                .add("Content-Type", "application/json;charset=UTF-8");
    }

    public static MultiMap getHeaders(Profile profile) {
        final var headers = SeedUtil.getHeaders();
        headers.add("telegram-data", profile.getQueryId());
        return headers;
    }

    public static MultiMap getHeaders(Profile profile, JsonObject content) {
        final var headers = SeedUtil.getHeaders(profile);
        headers.add("content-length", String.valueOf(content.encode().length()));
        return headers;
    }

    public static JsonObject toData(Buffer buffer) {
        return new JsonObject(buffer).getJsonObject("data");
    }

    public static JsonArray toDataArray(Buffer buffer) {
        return new JsonObject(buffer).getJsonArray("data");
    }

    public static long getNextMiningDuration(int level) {
        var timeToClaim = 0L;
        if (level == 0) {
            timeToClaim = 2;
        } else if (level == 1) {
            timeToClaim = 3;
        } else if (level == 2) {
            timeToClaim = 4;
        } else if (level == 3) {
            timeToClaim = 6;
        } else if (level == 4) {
            timeToClaim = 12;
        } else if (level == 5) {
            timeToClaim = 24;
        }

        return Duration.ofHours(timeToClaim).toMillis();
    }

}
