package dev.hieplp.telegram.bot.midas.common.model;

import io.vertx.core.json.JsonObject;
import lombok.Data;

@Data
public class UserInfo {

    private int tickets;

    public UserInfo(JsonObject js) {
        this.tickets = js.getInteger("tickets");
    }
}
