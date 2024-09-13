package dev.hieplp.telegram.bot.common.util;

import lombok.extern.slf4j.Slf4j;

import java.time.Duration;

@Slf4j
public class ThreadUtil {
    public static void sleep(long millis) {
        try {
            log.debug("Sleeping for {} ms", millis);
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void sleep(int seconds) {
        sleep(Duration.ofSeconds(seconds).toMillis());
    }

    public static void sleepSeconds(long seconds) {
        log.debug("Sleeping for {} seconds", seconds);
        sleep(Duration.ofSeconds(seconds).toMillis());
    }
}
