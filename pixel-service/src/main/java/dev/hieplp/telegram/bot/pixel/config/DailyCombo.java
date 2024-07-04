package dev.hieplp.telegram.bot.pixel.config;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class DailyCombo {

    private String id;

    private String status;

    private List<String> options;

    public Boolean canClaim() {
        return "ACTIVE".equalsIgnoreCase(status);
    }

    public Boolean canNotClaim() {
        return !canClaim();
    }
}
