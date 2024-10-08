package dev.hieplp.telegram.bot.notpixel.config;

import io.vertx.core.json.JsonObject;
import lombok.Data;

@Data
public class Task {
    private Integer id;
    private String name;
    private String type;
    private boolean isCompleted;

    public Task(JsonObject js) {
        this.id = js.getInteger("id");
        this.type = js.getString("type");
        this.name = js.getString("name");

        var finish = js.getInteger("isFinish");
        this.isCompleted = finish != null && finish == 1;
    }
}
