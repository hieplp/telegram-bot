package dev.hieplp.telegram.bot.cyberfinance.config;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Task {
    private String taskId;
    private String title;
}
