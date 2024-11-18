package dev.hieplp.telegram.bot.mq.util;


import dev.hieplp.telegram.bot.mq.config.Profile;
import io.vertx.core.MultiMap;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonObject;

import java.time.Duration;

public class MqUtil {
    public static MultiMap getHeaders() {
        final var headers = MultiMap.caseInsensitiveMultiMap();
        headers
                .add("host", "tgapp-api.matchain.io")
                .add("connection", "keep-alive")
                .add("accept", "application/json, text/plain, */*")
                .add("user-agent", "Mozilla/5.0 (Linux; Android 10; Redmi 4A / 5A Build/QQ3A.200805.001; wv) AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0 Chrome/86.0.4240.185 Mobile Safari/537.36")
                .add("content-type", "application/json")
                .add("origin", "https://tgapp.matchain.io")
                .add("x-requested-with", "tw.nekomimi.nekogram")
                .add("sec-fetch-site", "same-site")
                .add("sec-fetch-mode", "cors")
                .add("sec-fetch-dest", "empty")
                .add("referer", "https://tgapp.matchain.io/")
                .add("accept-language", "en,en-US;q=0.9");
        return headers;
    }

    public static MultiMap getHeaders(String content) {
        final var headers = MqUtil.getHeaders();
        headers.add("content-length", String.valueOf(content.length()));
        return headers;
    }

    public static MultiMap getHeaders(JsonObject content) {
        final var headers = MqUtil.getHeaders();
        headers.add("content-length", String.valueOf(content.encode().length()));
        return headers;
    }

    public static MultiMap getHeaders(Profile profile) {
        final var headers = MqUtil.getHeaders();
        headers.add("authorization", profile.getAccessToken());
        return headers;
    }

    public static MultiMap getHeaders(Profile profile, JsonObject content) {
        final var headers = MqUtil.getHeaders(profile);
        headers.add("content-length", String.valueOf(content.encode().length()));
        return headers;
    }

    public static JsonObject toData(Buffer buffer) {
        return new JsonObject(buffer).getJsonObject("data");
    }

    public static JsonObject getAuthReq(Profile profile) {
        var req = new JsonObject();
        req.put("uid", profile.getUid());
        return req;
    }

    public static void wait(int seconds) {
        try {
            Thread.sleep(Duration.ofSeconds(seconds).toMillis());
        } catch (InterruptedException ignored) {
        }
    }
}
