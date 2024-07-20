package dev.hieplp.telegram.bot.payload.proxy;

import dev.hieplp.telegram.bot.common.enums.proxy.ProxyLocation;
import dev.hieplp.telegram.bot.common.enums.proxy.ProxyStatus;
import dev.hieplp.telegram.bot.common.enums.proxy.ProxyType;

import java.sql.Timestamp;

public record UpdateProxyReq(
        String host,
        Integer port,
        String username,
        String password,
        ProxyType type,
        ProxyStatus status,
        Timestamp expiredAt,
        String shopId,
        ProxyLocation location
) {
}
