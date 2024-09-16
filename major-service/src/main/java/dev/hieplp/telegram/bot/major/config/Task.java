package dev.hieplp.telegram.bot.major.config;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Task {
    private String taskId;
    private String title;
    private String type;
    private Boolean status;
}
