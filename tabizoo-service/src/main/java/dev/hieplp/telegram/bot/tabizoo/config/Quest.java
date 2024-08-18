package dev.hieplp.telegram.bot.tabizoo.config;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class Quest {
    private Long questId;
    private String status;
    private List<Task> tasks;
}
