package dev.hieplp.telegram.bot.common.model.config;

import dev.hieplp.telegram.bot.common.model.TimeFarmProfile;
import lombok.Data;

import java.util.List;

@Data
public class TimeFarmConfig {
    private Integer durationInMinutes = 0;
    private List<TimeFarmProfile> profiles;
}
