package dev.hieplp.telegram.bot.common.util;

import java.time.*;
import java.time.format.DateTimeFormatter;

public class TimeUtil {
    public static Long toMillis(String time) {
        var instant = Instant.parse(time);
        return instant.toEpochMilli();
    }

    public static long toMillisFromLocalDate(String dateTimeString) {
        LocalDateTime localDateTime = LocalDateTime.parse(dateTimeString, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSS"));
        return localDateTime.toInstant(ZoneOffset.UTC).toEpochMilli();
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

    public static Long toMillis(int minutes) {
        return Duration.ofMinutes(minutes).toMillis();
    }
}