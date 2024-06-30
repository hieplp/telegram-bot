package dev.hieplp.telegram.bot.common.model.config;

import dev.hieplp.telegram.bot.common.model.ArixProfile;
import lombok.Data;

import java.util.List;

@Data
public class ArixConfig {
    private Integer durationInMinutes = 0;
    private List<ArixProfile> profiles;
}
