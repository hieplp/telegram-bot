package dev.hieplp.telegram.bot.banana.config;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CheckIn {
    private Integer taskId;
    private boolean claimed;
    private boolean available;
}
