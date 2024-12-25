package dev.hieplp.telegram.bot.mq.common.model;

import io.vertx.core.json.JsonObject;
import lombok.Data;

@Data
public class Task {
    private String name;
    private String type;
    private boolean complete;

    public Task(JsonObject js) {
        this.name = js.getString("name");
        this.type = js.getString("type");
        this.complete = js.getBoolean("complete", false);
    }
}
