package dev.hieplp.telegram.bot.uxuy.common.model;

import io.vertx.core.json.JsonObject;
import lombok.Data;

@Data
public class FarmInfo {

    private String id;
    private String groupId;
    private long farmTime;
    private long sysTime;
    private long coolDown;
    private boolean finished;
    private boolean rewarded;

    public FarmInfo(JsonObject js) {
        var result = js.getJsonObject("result");
        this.id = result.getString("id");
        this.groupId = result.getString("groupId");
        this.farmTime = result.getLong("farmTime");
        this.sysTime = result.getLong("sysTime");
        this.coolDown = result.getLong("coolDown");
        this.finished = result.getBoolean("finished");
        this.rewarded = result.getBoolean("rewarded");
    }
}
