package dev.hieplp.telegram.bot.payload.proxy;

public record ReplaceProxyReq(
        String oldHost,
        String host,
        int port,
        String username,
        String password
) {
}
