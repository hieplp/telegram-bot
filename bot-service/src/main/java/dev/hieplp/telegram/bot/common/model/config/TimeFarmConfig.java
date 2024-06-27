package dev.hieplp.telegram.bot.common.model.config;

import dev.hieplp.telegram.bot.common.model.TimeFarmProfile;
import lombok.Data;

import java.util.List;

@Data
public class TimeFarmConfig {
    private List<TimeFarmProfile> profiles;
}
