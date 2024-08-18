package dev.hieplp.telegram.bot.common.util;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

public class TimeUtil {
    public static Long toMillis(String time) {
        var instant = Instant.parse(time);
        return instant.toEpochMilli();
    }

    public static Long toMillis(Long seconds) {
        return seconds * 1000;
    }

    public static Long tomorrow() {
        var now = LocalDate.now().atStartOfDay();
        var tomorrow = now.plusDays(1);
        return tomorrow
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli();
    }
}