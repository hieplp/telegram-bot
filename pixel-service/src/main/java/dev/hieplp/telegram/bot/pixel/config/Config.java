package dev.hieplp.telegram.bot.pixel.config;

import dev.hieplp.telegram.bot.common.model.BaseProxy;
import lombok.Data;

import java.util.List;

@Data
public class Config {
    private Boolean runInstantly;
    private Integer durationInMinutes;
    private Integer dailyDurationInMinutes;
    private Integer comboDurationInMinutes;
    private String comboFile;
    private List<Profile> profiles;
    private List<BaseProxy> proxies;
}