package dev.hieplp.telegram.bot.toma.config;

import dev.hieplp.telegram.bot.common.model.BaseProxy;
import lombok.Data;

import java.util.List;

@Data
public class Config {
    private Boolean runInstantly;
    private Integer durationInMinutes;
    private Integer playDurationInMinutes;
    private Integer checkinDurationInMinutes;
    private List<Profile> profiles;
    private List<BaseProxy> proxies;
}