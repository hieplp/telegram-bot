package dev.hieplp.telegram.bot.payload.group;

import dev.hieplp.telegram.bot.common.enums.group.GroupStatus;
import dev.hieplp.telegram.bot.common.enums.group.GroupType;

public record CreateGroupReq(
        String name,
        String description,
        GroupStatus status,
        GroupType type
) {
}
