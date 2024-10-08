package dev.hieplp.telegram.bot.notpixel.config;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MineInfo {
    private double speedPerSecond;
    private long fromStart;
    private int claimed;
}
