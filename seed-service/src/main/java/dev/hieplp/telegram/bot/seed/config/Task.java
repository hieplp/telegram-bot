package dev.hieplp.telegram.bot.seed.config;

import io.vertx.core.json.JsonObject;
import lombok.Data;

@Data
public class Task {
    private String id;
    private String name;
    private String type;
    private boolean done;

    public Task(JsonObject js) {
        this.id = js.getString("id");
        this.name = js.getString("name");

        var taskUser = js.getJsonObject("task_user");
        if (taskUser != null) {
            this.done = taskUser.getBoolean("completed", false);
        }
    }
}
