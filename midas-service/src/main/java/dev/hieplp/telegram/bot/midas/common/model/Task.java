package dev.hieplp.telegram.bot.midas.common.model;

import dev.hieplp.telegram.bot.common.util.TimeUtil;
import io.vertx.core.json.JsonObject;
import lombok.Data;

@Data
public class Task {
    private String id;
    private String name;
    private String state;
    private String category;
    private long canBeClaimedAt;
    private boolean completed;

    public Task(JsonObject js) {
        this.id = js.getString("id");
        this.name = js.getString("name");
        this.state = js.getString("state");
        this.completed = js.getBoolean("completed");
        this.category = js.getString("category");

        var canBeClaimedAtStr = js.getString("canBeClaimedAt");
        if (canBeClaimedAtStr != null) {
            this.canBeClaimedAt = TimeUtil.toMillis(canBeClaimedAtStr);
        }
    }
}
