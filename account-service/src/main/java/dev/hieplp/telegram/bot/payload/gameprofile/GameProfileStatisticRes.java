package dev.hieplp.telegram.bot.payload.gameprofile;

import lombok.Builder;

@Builder
public record GameProfileStatisticRes(
        long total,
        long active,
        long inactive
) {
}
