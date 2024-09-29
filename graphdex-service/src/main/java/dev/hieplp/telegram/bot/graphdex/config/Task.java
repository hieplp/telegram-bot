package dev.hieplp.telegram.bot.graphdex.config;

import io.vertx.core.json.JsonObject;
import lombok.Data;

@Data
public class Task {
    private String id;
    private String name;
    private boolean isCompleted;

    public Task(JsonObject js) {
        this.id = js.getString("id");
        this.name = js.getString("name");
        this.isCompleted = js.getBoolean("is_completed", false);
    }
}
