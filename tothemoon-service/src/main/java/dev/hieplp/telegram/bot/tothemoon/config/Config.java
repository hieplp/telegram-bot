package dev.hieplp.telegram.bot.tothemoon.config;

import dev.hieplp.telegram.bot.common.model.BaseProxy;
import lombok.Data;

import java.util.List;

@Data
public class Config {
    private Boolean runInstantly;
    private Integer durationInMinutes;
    private Integer checkinDurationInMinutes;
    private Integer exploreDurationInMinutes;
    private Integer tasksDurationInMinutes;
    private List<Profile> profiles;
    private List<BaseProxy> proxies;
}