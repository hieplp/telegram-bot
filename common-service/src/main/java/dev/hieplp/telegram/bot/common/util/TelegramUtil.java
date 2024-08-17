package dev.hieplp.telegram.bot.common.util;

import dev.hieplp.telegram.bot.common.model.TelegramUser;
import io.vertx.core.json.JsonObject;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class TelegramUtil {

    public static final String T_ID = "id";
    public static final String T_UID = "uid";
    public static final String T_FIRST_NAME = "first_name";
    public static final String T_LAST_NAME = "last_name";
    public static final String T_USERNAME = "username";

    public static String parseQueryId(String queryId) {
        var params = parseQueryIdIntoArray(queryId);

        String userData = null;
        for (String param : params) {
            if (param.startsWith("user=")) {
                userData = param.substring(5);
                break;
            }
        }
        return userData;
    }

    public static TelegramUser getTelegramUser(String queryId) {
        var params = parseQueryIdIntoArray(queryId);
        for (var param : params) {
            if (param.startsWith("user=")) {
                var t = param.substring("user=".length());
                return JsonUtil.fromJson(param.substring("user=".length()), TelegramUser.class);
            }
        }

        return new TelegramUser();
    }

    public static JsonObject parseQueryIdIntoJs(String data) {
        var parsedQuery = parseQueryString(data);
        var finalJson = new JsonObject();

        for (var entry : parsedQuery.entrySet()) {
            var key = entry.getKey();
            var value = entry.getValue();

            if ("user".equals(key) && value != null) {
                var userJsonStr = URLDecoder.decode(value, StandardCharsets.UTF_8);
                finalJson.put(key, new JsonObject(userJsonStr));
            } else {
                finalJson.put(key, value);
            }
        }

        return finalJson;
    }

    private static Map<String, String> parseQueryString(String data) {
        var queryPairs = new HashMap<String, String>();
        var pairs = data.split("&");

        for (var pair : pairs) {
            var idx = pair.indexOf("=");
            var key = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8);
            var value = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8);
            queryPairs.put(key, value);
        }

        return queryPairs;
    }

    public static String[] parseQueryIdIntoArray(String queryId) {
        var decoded = URLDecoder.decode(queryId, StandardCharsets.UTF_8);
        return decoded.split("&");
    }
}
