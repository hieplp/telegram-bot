package dev.hieplp.telegram.bot.common.util;

import java.time.Instant;

public class TimeUtil {
    public static Long toMillis(String time) {
        var instant = Instant.parse(time);
        return instant.toEpochMilli();
    }

    public static Long toMillis(Long seconds) {
        return seconds * 1000;
    }
}