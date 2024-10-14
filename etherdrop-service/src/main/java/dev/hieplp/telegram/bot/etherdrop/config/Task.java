package dev.hieplp.telegram.bot.etherdrop.config;

import io.vertx.core.json.JsonObject;
import lombok.Data;

@Data
public class Task {
    private String id;
    private String name;
    private boolean claimAllowed;
    private String status;

    public Task(JsonObject js) {
        this.id = js.getString("id");
        this.name = js.getString("name");
        this.status = js.getString("status");
        this.claimAllowed = js.getBoolean("claimAllowed", false);
    }
}
