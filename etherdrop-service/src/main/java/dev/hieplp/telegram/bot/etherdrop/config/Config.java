package dev.hieplp.telegram.bot.etherdrop.config;

import dev.hieplp.telegram.bot.common.model.CommonConfig;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class Config extends CommonConfig {
    private Integer claimDurationInMinutes = 0;
    private Integer taskDurationInMinutes = 0;
    private Integer mineDurationInMinutes = 0;
    private Integer farmDurationInMinutes = 0;
    private Integer checkInDurationInMinutes = 0;
}