package dev.hieplp.telegram.bot.tondrips.config;

import io.vertx.core.json.JsonObject;
import lombok.Data;

@Data
public class Task {
    private String taskId;
    private String name;

    public Task(JsonObject json) {
        this.taskId = json.getString("social_id");
        this.name = json.getString("text");
    }
}
