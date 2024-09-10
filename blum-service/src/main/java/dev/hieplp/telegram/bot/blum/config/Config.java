package dev.hieplp.telegram.bot.blum.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import dev.hieplp.telegram.bot.common.model.CommonConfig;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class Config extends CommonConfig {
    private String gameId;
    private String confApiHost;
    private Integer reloadInMinutes;
    private Integer durationInMinutes;
    private Integer taskDurationInMinutes;
    private Integer checkinDurationInMinutes;
    private Integer playDurationInMinutes;
}