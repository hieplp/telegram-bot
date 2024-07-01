package dev.hieplp.telegram.bot.common.util;

public class RandomUtil {
    public static Integer randomInt(Integer min, Integer max) {
        return (int) (Math.random() * (max - min + 1) + min);
    }
}
