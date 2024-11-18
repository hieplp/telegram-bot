package dev.hieplp.telegram.bot.mq.common.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class GameConfig {
    private int claimDuration;
    private int minPoints;
    private int maxPoints;
}
