package dev.hieplp.telegram.bot.tabizoo.config;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Task {
    private Long taskId;
    private String name;
    private String status;
    private String type;
}
