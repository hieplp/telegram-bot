package dev.hieplp.telegram.bot.leapapp.common.model;

import io.vertx.core.json.JsonObject;
import lombok.Data;

@Data
public class HourlyReward {
    private int gameTicket;
    private int points;
    private long nextClaimAt;
    private boolean canClaim;

    public HourlyReward(JsonObject js) {
        this.gameTicket = js.getInteger("game_tickets");
        this.points = js.getInteger("points");
        this.nextClaimAt = js.getLong("next_claim_time");
        this.canClaim = js.getBoolean("can_claim", false);
    }
}
