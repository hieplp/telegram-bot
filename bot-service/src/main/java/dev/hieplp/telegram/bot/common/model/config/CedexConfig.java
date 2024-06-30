package dev.hieplp.telegram.bot.common.model.config;

import dev.hieplp.telegram.bot.common.model.CedexProfile;
import lombok.Data;

import java.util.List;

@Data
public class CedexConfig {
    private Integer durationInMinutes = 0;
    private List<CedexProfile> profiles;
}
