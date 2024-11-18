package dev.hieplp.telegram.bot.mq.config;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Game {
    private String gameId;
    private Integer gameCount;
}
