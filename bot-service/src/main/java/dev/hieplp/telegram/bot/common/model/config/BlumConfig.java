package dev.hieplp.telegram.bot.common.model.config;

import dev.hieplp.telegram.bot.common.model.BlumProfile;
import lombok.Data;

import java.util.List;

@Data
public class BlumConfig {
    private Integer durationInMinutes = 0;

    private Integer playGameDurationInMinutes = 0;

    private Integer minPoint;

    private Integer maxPoint;

    private List<BlumProfile> profiles;
}
