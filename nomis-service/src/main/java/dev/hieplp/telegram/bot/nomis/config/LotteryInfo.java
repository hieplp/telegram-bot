package dev.hieplp.telegram.bot.nomis.config;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LotteryInfo {
    private Integer remaining;
    private Boolean status;
}
