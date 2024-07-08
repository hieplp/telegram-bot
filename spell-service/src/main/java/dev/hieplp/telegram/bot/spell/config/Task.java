package dev.hieplp.telegram.bot.spell.config;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Task {
    private String taskId;
    private String state;
    private String type;
    private int priority;
}
