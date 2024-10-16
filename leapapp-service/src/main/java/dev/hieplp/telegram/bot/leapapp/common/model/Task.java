package dev.hieplp.telegram.bot.leapapp.common.model;

import io.vertx.core.json.JsonObject;
import lombok.Data;

@Data
public class Task {
    private String id;
    private String name;
    private String status;
    private boolean canClaim;

    public Task(JsonObject js) {
        this.id = js.getString("id");
        this.name = js.getString("name");
        this.status = js.getString("status");


    }
}
