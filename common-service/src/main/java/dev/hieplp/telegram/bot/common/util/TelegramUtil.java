package dev.hieplp.telegram.bot.common.util;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

public class TelegramUtil {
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
}
