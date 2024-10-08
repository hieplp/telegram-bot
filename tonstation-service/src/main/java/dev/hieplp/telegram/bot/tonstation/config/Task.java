package dev.hieplp.telegram.bot.tonstation.config;

import io.vertx.core.json.JsonObject;
import lombok.Data;

@Data
public class Task {
    private String id;
    private String description;
    private String status;
    private String project;

    public Task(JsonObject js) {
        this.id = js.getString("id");
        this.description = js.getString("description");
        this.status = js.getString("status");
        this.project = js.getString("project");
    }
}
