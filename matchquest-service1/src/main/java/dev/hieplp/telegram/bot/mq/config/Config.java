package dev.hieplp.telegram.bot.mq.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import dev.hieplp.telegram.bot.common.model.CommonConfig;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class Config extends CommonConfig {
    private Boolean runInstantly;
    private Integer durationInMinutes = 0;
    private Integer gameDurationInMinutes = 0;
}
