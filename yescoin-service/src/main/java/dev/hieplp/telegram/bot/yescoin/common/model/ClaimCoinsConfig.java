package dev.hieplp.telegram.bot.yescoin.common.model;

import lombok.Data;

@Data
public class ClaimCoinsConfig {
    private int claimDuration;
    private int minCoinsPerClaim;
    private int maxCoinsPerClaim;
}
