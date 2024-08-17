package dev.hieplp.telegram.bot.tothemoon.config;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Task {
    private Long taskId;
    private String name;
    private Integer status;
}
