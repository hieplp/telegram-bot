package dev.hieplp.telegram.bot.cryptorank.common.util;

import dev.hieplp.telegram.bot.common.util.TelegramUtil;

import java.util.Base64;

public class TokenUtil {
    public static String generateJwt(String queryId) {
        // Convert the data object to a JSON string
        var jsonObject = TelegramUtil.parseQueryIdIntoJs(queryId);
        var jsonStr = jsonObject.toString();

        // Encode the JSON string to UTF-8 bytes
        byte[] utf8Bytes = jsonStr.getBytes(java.nio.charset.StandardCharsets.UTF_8);

        //
        return Base64.getEncoder().encodeToString(utf8Bytes);
    }
}
