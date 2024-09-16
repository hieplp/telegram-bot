package dev.hieplp.telegram.bot.major.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import dev.hieplp.telegram.bot.common.model.CommonConfig;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Config extends CommonConfig {
    private Integer durationInMinutes;
    private Integer checkinDurationInMinutes;
    private Integer tasksDurationInMinutes;
    private Integer holdCoinDurationInMinutes;
    private Integer spinRouletteDurationInMinutes;
    private Integer swipeCoinDurationInMinutes;
    private Integer puzzleDurovDurationInMinutes;
}