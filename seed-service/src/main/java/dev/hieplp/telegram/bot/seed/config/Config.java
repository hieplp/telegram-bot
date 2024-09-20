package dev.hieplp.telegram.bot.seed.config;

import dev.hieplp.telegram.bot.common.model.CommonConfig;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class Config extends CommonConfig {
    private Integer durationInMinutes = 0;
    private Integer taskDurationInMinutes = 0;
    private Integer checkinDurationInMinutes = 0;
}