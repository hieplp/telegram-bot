package dev.hieplp.telegram.bot.tondrips.config;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MiningInfo {
    private String state;
    private Long nextClaimAt;
}
