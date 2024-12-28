package dev.hieplp.telegram.bot.midas.common.model;

import io.vertx.core.json.JsonObject;
import lombok.Data;

@Data
public class CheckinInfo {
    private boolean claimable;
    private int streakDaysCount;

    public CheckinInfo(JsonObject js) {
        this.claimable = js.getBoolean("claimable");
        this.streakDaysCount = js.getInteger("streakDaysCount");
    }
}
