package dev.hieplp.telegram.bot.common.model.config;

import dev.hieplp.telegram.bot.common.model.GameeProfile;
import lombok.Data;

import java.util.List;

@Data
public class GameeConfig {
    private Integer durationInMinutes = 0;
    private List<GameeProfile> profiles;
}
