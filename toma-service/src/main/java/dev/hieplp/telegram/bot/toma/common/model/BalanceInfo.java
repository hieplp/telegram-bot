package dev.hieplp.telegram.bot.toma.common.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BalanceInfo {
    private long nextClaimedAt;
    private boolean canClaim;
    private long nextCheckinAt;
    private int playPasses;
}
