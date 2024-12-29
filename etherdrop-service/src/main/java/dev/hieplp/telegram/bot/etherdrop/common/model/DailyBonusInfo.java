package dev.hieplp.telegram.bot.etherdrop.common.model;

import io.vertx.core.json.JsonObject;
import lombok.Data;

@Data
public class DailyBonusInfo {

    private boolean result;

    public DailyBonusInfo(JsonObject js) {
        var resultStr = js.getString("result");
        if (resultStr != null) {
            result = Boolean.parseBoolean(resultStr);
        }
    }
}
