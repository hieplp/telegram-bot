package dev.hieplp.telegram.bot.payload.provider;

import dev.hieplp.telegram.bot.common.enums.provider.ProviderType;

public record CreateProviderReq(
        String name,
        String link,
        ProviderType type
) {
}
