package dev.hieplp.telegram.bot.pitchtalk.common.model;

import io.vertx.core.json.JsonObject;
import lombok.Data;

@Data
public class Task {
    private String id;
    private String title;
    private String status;

    public Task(JsonObject js) {
        this.id = js.getString("id");
        this.status = js.getString("status");

        var template = js.getJsonObject("template");
        this.title = template.getString("title");
    }
}
