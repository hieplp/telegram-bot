package dev.hieplp.telegram.bot.etherdrop.common.model;

import io.vertx.core.json.JsonObject;
import lombok.Data;

@Data
public class UserInfo {

    private boolean welcomeBonusReceived;

    public UserInfo(JsonObject js) {
        // Welcome bonus
        var welcomeBonusReceivedStr = js.getString("welcomeBonusReceived");
        if (welcomeBonusReceivedStr != null) {
            welcomeBonusReceived = Boolean.parseBoolean(welcomeBonusReceivedStr);
        }

    }
}
