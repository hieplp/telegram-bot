package dev.hieplp.telegram.bot.taman.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import dev.hieplp.telegram.bot.common.model.BaseProxy;
import lombok.Data;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class Config {
    private Boolean runInstantly;
    private Integer durationInMinutes;
    private Integer tasksDurationInMinutes;
    private List<Profile> profiles;
    private List<BaseProxy> proxies;
}