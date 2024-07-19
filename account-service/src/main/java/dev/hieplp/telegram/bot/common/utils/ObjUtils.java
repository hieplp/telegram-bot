package dev.hieplp.telegram.bot.common.utils;

public class ObjUtils {
    public static <T> T getOrDefault(T value, T defaultValue) {
        return value == null ? defaultValue : value;
    }
}
