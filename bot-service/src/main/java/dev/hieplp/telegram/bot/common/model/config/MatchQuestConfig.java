package dev.hieplp.telegram.bot.common.model.config;

import dev.hieplp.telegram.bot.common.model.MatchQuestProfile;
import lombok.Data;

import java.util.List;

@Data
public class MatchQuestConfig {
    List<MatchQuestProfile> profiles;
    private Integer durationInMinutes = 0;
}
