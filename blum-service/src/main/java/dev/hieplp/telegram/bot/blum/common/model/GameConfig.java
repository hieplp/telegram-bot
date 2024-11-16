package dev.hieplp.telegram.bot.blum.common.model;

import lombok.Data;

@Data
public class GameConfig {
    private int claimDuration;
    private int maxPlayPasses;
    private int minPoints;
    private int maxPoints;
}
