package dev.hieplp.telegram.bot.payload.profile;

import dev.hieplp.telegram.bot.common.enums.profile.ProfileLocation;
import dev.hieplp.telegram.bot.common.enums.profile.ProfileStatus;
import dev.hieplp.telegram.bot.common.enums.profile.ProfileType;

public record UpdateProfileReq(
        String phoneNumber,
        String description,
        String proxyId,
        String shopId,
        String groupId,
        ProfileStatus status,
        ProfileType type,
        ProfileLocation location,
        String fa2Code
) {
}
