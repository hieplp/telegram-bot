package dev.hieplp.telegram.bot.frogfarm.common.model;

import io.vertx.core.json.JsonObject;
import lombok.Data;

@Data
public class Task {
    private int id;
    private String title;
    private String type;
    private int input;

    public Task(JsonObject js) {
        this.id = js.getInteger("id", 0);
        this.title = js.getString("title_en");
        this.type = js.getString("type");
        this.input = js.getInteger("input", 0);
    }
}
