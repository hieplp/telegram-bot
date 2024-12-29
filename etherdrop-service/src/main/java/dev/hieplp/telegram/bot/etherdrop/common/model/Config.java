package dev.hieplp.telegram.bot.etherdrop.common.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import dev.hieplp.telegram.bot.common.model.CommonConfig;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class Config extends CommonConfig {
    private int dailyBonusDuration;
    private int welcomeBonusDuration;
    private int tasksDuration;
    private PlaceOrderConfig placeOrderConfig;
}