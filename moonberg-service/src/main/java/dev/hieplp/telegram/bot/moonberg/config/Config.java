package dev.hieplp.telegram.bot.moonberg.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import dev.hieplp.telegram.bot.common.model.BaseProxy;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Config {
    private Boolean runInstantly;
    private Integer durationInMinutes;
    private Integer checkinDurationInMinutes;
    private List<Profile> profiles;
    private List<BaseProxy> proxies;
}