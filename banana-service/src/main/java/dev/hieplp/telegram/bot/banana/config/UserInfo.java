package dev.hieplp.telegram.bot.banana.config;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserInfo {
    private int maxClickCount;
    private int totalClickCount;

    private boolean countdownEnd;
    private Long lastCountdownStartTime;
}
