package dev.hieplp.telegram.bot.common.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CommonConfig {
    private String gameId;
    private String confApiHost;
    private String configApiToken;
    private Integer reloadInMinutes = 0;
}
