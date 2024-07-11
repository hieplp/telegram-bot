package dev.hieplp.telegram.bot.payload.proxy;

import dev.hieplp.telegram.bot.common.enums.proxy.ProxyType;

public record CreateProxyReq(
        String host,
        Integer port,
        String username,
        String password,
        ProxyType type
) {

}
