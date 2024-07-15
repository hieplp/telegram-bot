package dev.hieplp.telegram.bot.payload.provider;

import dev.hieplp.telegram.bot.common.enums.provider.ProviderStatus;
import dev.hieplp.telegram.bot.common.enums.provider.ProviderType;

public record UpdateProviderReq(
        String name,
        String link,
        String description,
        ProviderType type,
        ProviderStatus status
) {
}
