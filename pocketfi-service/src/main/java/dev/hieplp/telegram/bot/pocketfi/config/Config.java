package dev.hieplp.telegram.bot.pocketfi.config;

import dev.hieplp.telegram.bot.common.model.CommonConfig;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class Config extends CommonConfig {
    private Boolean runInstantly;
    private Integer durationInMinutes;
}