package dev.hieplp.telegram.bot.payload.proxy;

public record UpdateProxyReq(
        String host,
        Integer port,
        String username,
        String password
) {
}
