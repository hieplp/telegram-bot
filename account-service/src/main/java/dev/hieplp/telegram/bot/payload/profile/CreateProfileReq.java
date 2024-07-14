package dev.hieplp.telegram.bot.payload.profile;

import dev.hieplp.telegram.bot.common.enums.profile.ProfileStatus;
import dev.hieplp.telegram.bot.common.enums.profile.ProfileType;

public record CreateProfileReq(
        String phoneNumber,
        String providerId,
        String proxyId,
        ProfileStatus status,
        ProfileType type
) {
}
