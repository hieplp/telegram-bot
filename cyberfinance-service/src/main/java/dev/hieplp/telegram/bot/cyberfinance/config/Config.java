package dev.hieplp.telegram.bot.cyberfinance.config;

import dev.hieplp.telegram.bot.common.model.BaseProxy;
import lombok.Data;

import java.util.List;

@Data
public class Config {
    private Boolean runInstantly;
    private Integer durationInMinutes;
    private Integer tasksDurationInMinutes;
    private Integer adsDurationInMinutes;
    private Integer boostDurationInMinutes;
    private List<Profile> profiles;
    private List<BaseProxy> proxies;
}