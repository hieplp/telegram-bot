package dev.hieplp.telegram.bot.tonstation.config;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FarmInfo {
    private boolean started;
    private Long nextClaimedAt;
    private String farmId;
}
