package dev.hieplp.telegram.bot.leapapp.common.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import dev.hieplp.telegram.bot.common.model.CommonConfig;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class Config extends CommonConfig {
    private int checkInDuration;
    private int hourlyRewardDuration;
    private int farmDuration;
    private int tasksDuration;
    private PlayGameConfig playGameConfig;
}