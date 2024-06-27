package dev.hieplp.telegram.bot.common.model.config;

import dev.hieplp.telegram.bot.common.model.GameeProfile;
import lombok.Data;

import java.util.List;

@Data
public class GameeConfig {
    private List<GameeProfile> profiles;
}
