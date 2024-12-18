package dev.hieplp.telegram.bot.nodewars.common.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import dev.hieplp.telegram.bot.common.model.CommonConfig;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class Config extends CommonConfig {
    private int checkinDuration;
    private int claimDuration;
    private int claimTasksDuration;
    private GameConfig gameConfig;
}