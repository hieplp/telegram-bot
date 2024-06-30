package dev.hieplp.telegram.bot.common.model.config;

import dev.hieplp.telegram.bot.common.model.CexpProfile;
import lombok.Data;

import java.util.List;

@Data
public class CexpConfig {
    private Integer durationInMinutes = 0;
    private List<CexpProfile> profiles;
}
