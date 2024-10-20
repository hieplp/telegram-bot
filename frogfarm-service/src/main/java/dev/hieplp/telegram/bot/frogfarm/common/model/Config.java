package dev.hieplp.telegram.bot.frogfarm.common.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import dev.hieplp.telegram.bot.common.model.CommonConfig;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class Config extends CommonConfig {
    private int checkInDuration;
    private int rewardDuration;
    private int hourlyRewardDuration;
    private int farmDuration;
    private int tasksDuration;
}