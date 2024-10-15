package dev.hieplp.telegram.bot.pitchtalk.common.model;

import dev.hieplp.telegram.bot.common.util.TimeUtil;
import io.vertx.core.json.JsonObject;
import lombok.Data;

@Data
public class FarmInfo {
    private String id;
    private long startTime;
    private long endTime;
    private boolean isClaimed;
    private boolean isActive;

    public FarmInfo(JsonObject jsonObject) {
        this.id = jsonObject.getString("id");
        this.isClaimed = jsonObject.getBoolean("isClaimed", false);
        this.isActive = jsonObject.getBoolean("isActive", false);

        if (jsonObject.containsKey("startTime")) {
            var startTimeStr = jsonObject.getString("startTime");
            this.startTime = TimeUtil.toMillis(startTimeStr);
        }

        if (jsonObject.containsKey("endTime")) {
            var endTimeStr = jsonObject.getString("endTime");
            this.endTime = TimeUtil.toMillis(endTimeStr);
        }
    }

    public boolean isCompleted() {
        return System.currentTimeMillis() > endTime;
    }

    public boolean isStarted() {
        return startTime == 0 || System.currentTimeMillis() > startTime;
    }
}
