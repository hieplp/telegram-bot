package dev.hieplp.telegram.bot.leapapp.common.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PlayGameConfig {
    private int playGamesDuration;
    private int maxGameTickets;
    private int minGamePoints;
    private int maxGamePoints;
    private int minPlayTime;
    private int maxPlayTime;
}
