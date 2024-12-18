package dev.hieplp.telegram.bot.nodewars.common.model;

import io.vertx.core.json.JsonObject;
import lombok.Data;

@Data
public class Task {
    private String id;
    private String title;
    private String type;
    private String status;

    public Task(JsonObject js) {
        this.id = js.getString("id");
        this.title = js.getString("title");
        this.type = js.getString("type");
        this.status = js.getString("status");
    }
}
