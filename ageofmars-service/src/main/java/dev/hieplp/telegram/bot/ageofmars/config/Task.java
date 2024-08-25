package dev.hieplp.telegram.bot.ageofmars.config;

import io.vertx.core.json.JsonObject;
import lombok.Data;

@Data
public class Task {
    private String taskId;
    private String title;
    private String status;

    public Task(JsonObject js) {
        this.taskId = js.getString("id");
        this.title = js.getString("title");
        this.status = js.getString("status");
    }
}
