package dev.hieplp.telegram.bot.major.config;

import dev.hieplp.telegram.bot.common.model.BaseProxy;
import dev.hieplp.telegram.bot.common.model.CommonConfig;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class Config extends CommonConfig {
    private Integer durationInMinutes;
    private Integer checkinDurationInMinutes;
    private Integer tasksDurationInMinutes;
    private Integer holdCoinDurationInMinutes;
    private Integer spinRouletteDurationInMinutes;
}