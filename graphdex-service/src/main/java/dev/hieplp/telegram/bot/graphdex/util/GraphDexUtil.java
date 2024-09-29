package dev.hieplp.telegram.bot.graphdex.util;


import dev.hieplp.telegram.bot.common.util.TimeUtil;
import dev.hieplp.telegram.bot.graphdex.config.Profile;
import io.vertx.core.MultiMap;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

public class GraphDexUtil {
    public static MultiMap getHeaders() {
        return MultiMap.caseInsensitiveMultiMap()
                .add("Accept", "application/json, text/plain, */*")
                .add("user-agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36")
                .add("Origin", "https://front-bot.graphdex.app")
                .add("Referer", "https://front-bot.graphdex.app/")
                .add("Content-Type", "application/json;charset=UTF-8");
    }

    public static MultiMap getHeaders(String content) {
        final var headers = GraphDexUtil.getHeaders();
        headers.add("content-length", String.valueOf(content.length()));
        return headers;
    }

    public static MultiMap getHeaders(JsonObject content) {
        final var headers = GraphDexUtil.getHeaders();
        headers.add("content-length", String.valueOf(content.encode().length()));
        return headers;
    }

    public static MultiMap getHeaders(Profile profile) {
        final var headers = GraphDexUtil.getHeaders();
        headers.add("x-tg-init-data", profile.getQueryId());
        return headers;
    }

    public static MultiMap getHeaders(Profile profile, JsonObject content) {
        final var headers = GraphDexUtil.getHeaders(profile);
        headers.add("content-length", String.valueOf(content.encode().length()));
        return headers;
    }

    public static JsonObject toData(Buffer buffer) {
        return new JsonObject(buffer);
    }

    public static JsonArray toDataArray(Buffer buffer) {
        return new JsonArray(buffer);
    }

    public static Profile appendTradeInfo(JsonObject passiveIncome, Profile profile) {
        var isStarted = passiveIncome.getBoolean("isStarted");
        profile.setTradeStarted(isStarted);

        var isCompleted = passiveIncome.getBoolean("isComplete");
        profile.setTradeCompleted(isCompleted);

        var lastTradeAt = passiveIncome.getString("last");
        profile.setLastTradedAt(TimeUtil.toMillis(lastTradeAt));

        var nextTradeAt = passiveIncome.getString("next");
        profile.setNextTradeAt(TimeUtil.toMillis(nextTradeAt));

        return profile;
    }

}
