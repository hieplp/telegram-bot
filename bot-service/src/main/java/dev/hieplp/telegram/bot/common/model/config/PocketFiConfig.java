package dev.hieplp.telegram.bot.common.model.config;

import dev.hieplp.telegram.bot.common.model.PocketFiProfile;
import lombok.Data;

import java.util.List;

@Data
public class PocketFiConfig {
    private Integer durationInMinutes = 0;
    private List<PocketFiProfile> profiles;
}
