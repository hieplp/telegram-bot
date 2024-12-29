package dev.hieplp.telegram.bot.etherdrop.common.model;

import lombok.Data;

@Data
public class PlaceOrderConfig {
    private String coin;
    private long duration;
    private String tradeType;
}
