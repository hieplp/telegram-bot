package dev.hieplp.telegram.bot.uxuy.common.model;

import io.vertx.core.json.JsonObject;
import lombok.Data;

@Data
public class Task {

    private String id;
    private String name;
    private long checkAt;
    private boolean clicked;
    private boolean finished;
    private boolean rewarded;
    private int state;

    public Task(JsonObject js) {
        this.id = js.getString("id");
        this.name = js.getString("name");
        this.checkAt = js.getLong("checkAt");
        this.clicked = js.getBoolean("clicked");
        this.finished = js.getBoolean("finished");
        this.rewarded = js.getBoolean("rewarded");
        this.state = js.getInteger("state");
    }
}
