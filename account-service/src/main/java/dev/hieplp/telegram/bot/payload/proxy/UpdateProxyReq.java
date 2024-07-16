package dev.hieplp.telegram.bot.payload.proxy;

import dev.hieplp.telegram.bot.common.enums.proxy.ProxyStatus;
import dev.hieplp.telegram.bot.common.enums.proxy.ProxyType;

public record UpdateProxyReq(
        String host,
        Integer port,
        String username,
        String password,
        ProxyType type,
        ProxyStatus status,
        String shopId
) {
}
