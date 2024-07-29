package dev.hieplp.telegram.bot.payload.profile;

import dev.hieplp.telegram.bot.common.enums.profile.ProfileLocation;
import dev.hieplp.telegram.bot.common.enums.profile.ProfileType;

public record CreateProfileReq(
        String phoneNumber,
        String groupId,
        String shopId,
        String proxyId,
        ProfileType type,
        ProfileLocation location,
        String fa2Code
) {
}
