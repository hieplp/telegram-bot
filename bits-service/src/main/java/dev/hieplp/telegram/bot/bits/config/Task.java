package dev.hieplp.telegram.bot.bits.config;

import io.vertx.core.json.JsonObject;
import lombok.Data;

@Data
public class Task {
    private String name;
    private String status;

    public Task(JsonObject js) {
        var socialTask = js.getJsonObject("socialTask");
        this.name = socialTask.getString("name");
        this.status = js.getString("status", "None");
    }
}
