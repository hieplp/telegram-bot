package dev.hieplp.telegram.bot.ageofmars.config;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BoostInfo {
    private TapInfo tap;
    private CollectorInfo collector;
}
