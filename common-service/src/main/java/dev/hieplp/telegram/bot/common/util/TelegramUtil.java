package dev.hieplp.telegram.bot.common.util;

import dev.hieplp.telegram.bot.common.model.TelegramUser;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

public class TelegramUtil {

    public static final String T_ID = "id";
    public static final String T_UID = "uid";
    public static final String T_FIRST_NAME = "first_name";
    public static final String T_LAST_NAME = "last_name";
    public static final String T_USERNAME = "username";

    public static String parseQueryId(String queryId) {
        var decoded = URLDecoder.decode(queryId, StandardCharsets.UTF_8);
        var params = decoded.split("&");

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
        var decoded = URLDecoder.decode(queryId, StandardCharsets.UTF_8);

        var params = decoded.split("&");
        for (var param : params) {
            if (param.startsWith("user=")) {
                var t = param.substring("user=".length());
                return JsonUtil.fromJson(param.substring("user=".length()), TelegramUser.class);
            }
        }

        return new TelegramUser();
    }
}
