package dev.hieplp.telegram.bot.payload.proxy;

import dev.hieplp.telegram.bot.common.enums.proxy.ProxyLocation;
import dev.hieplp.telegram.bot.common.enums.proxy.ProxyType;

import java.sql.Timestamp;

public record CreateProxyReq(
        String host,
        Integer port,
        String username,
        String password,
        ProxyType type,
        Timestamp expiredAt,
        String shopId,
        ProxyLocation location
) {
}
