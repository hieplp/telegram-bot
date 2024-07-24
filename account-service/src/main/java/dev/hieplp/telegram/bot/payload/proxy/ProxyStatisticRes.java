package dev.hieplp.telegram.bot.payload.proxy;

import lombok.Builder;

@Builder
public record ProxyStatisticRes(
        int total,
        int active,
        int inactive,
        int expired,
        int soonExpired
) {
}
