package dev.hieplp.telegram.bot.agent301.config;

import dev.hieplp.telegram.bot.common.model.CommonConfig;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class Config extends CommonConfig {
    private Integer durationInMinutes;
    private Integer taskDurationInMinutes;
}