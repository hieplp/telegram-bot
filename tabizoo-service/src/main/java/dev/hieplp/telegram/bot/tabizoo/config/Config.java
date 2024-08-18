package dev.hieplp.telegram.bot.tabizoo.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import dev.hieplp.telegram.bot.common.model.BaseProxy;
import lombok.Data;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class Config {
    private Boolean runInstantly;
    private Integer durationInMinutes;
    private Integer checkinDurationInMinutes;
    private Integer upgradeDurationInMinutes;
    private List<Profile> profiles;
    private List<BaseProxy> proxies;
}