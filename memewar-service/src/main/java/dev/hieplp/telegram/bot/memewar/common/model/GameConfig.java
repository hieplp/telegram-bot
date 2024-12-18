package dev.hieplp.telegram.bot.memewar.common.model;

import lombok.Data;

@Data
public class GameConfig {
    private String payloadServer;
    private int claimDuration;
    private int maxPlayPasses;
    private int minPoints;
    private int maxPoints;
}
