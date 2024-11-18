package dev.hieplp.telegram.bot.mq.common.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FarmingInfo {
    private Long nextClaimedAt;
}
