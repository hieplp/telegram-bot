package dev.hieplp.telegram.bot.ageofmars.config;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MiningInfo {
    private Long energy;
    private Integer maxTaps;
    private Integer availableTaps;
    private Double tapRecoverPerSec;
    private String collectorStatus;
}
