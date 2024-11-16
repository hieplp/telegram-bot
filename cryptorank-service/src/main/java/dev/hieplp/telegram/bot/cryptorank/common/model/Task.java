package dev.hieplp.telegram.bot.cryptorank.common.model;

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
        this.type = js.getString("type");
        this.done = js.getBoolean("isDone", false);
    }
}
