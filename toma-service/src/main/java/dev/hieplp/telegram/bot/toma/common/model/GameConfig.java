package dev.hieplp.telegram.bot.toma.common.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class GameConfig {
    private int claimDuration;
    private int maxPlayPasses;
    private int minPoints;
    private int maxPoints;
}
