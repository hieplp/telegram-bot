package dev.hieplp.telegram.bot.leapapp.common.model;

import io.vertx.core.json.JsonObject;
import lombok.Data;

@Data
public class UserInfo {
    private int gameTicket;
    private int points;

    public UserInfo(JsonObject js) {
        this.gameTicket = js.getInteger("game_tickets");
        this.points = js.getInteger("points");
    }
}
