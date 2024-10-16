package dev.hieplp.telegram.bot.leapapp.common.model;

import io.vertx.core.json.JsonObject;
import lombok.Data;

@Data
public class DailyReward {
    private int gameTicket;
    private int point;
    private int xDays;
    private long nextClaimAt;
    private boolean canClaim;

    public DailyReward(JsonObject js) {
        this.gameTicket = js.getInteger("game_tickets");
        this.point = js.getInteger("point");
        this.xDays = js.getInteger("xDays");
        this.nextClaimAt = js.getLong("next_claim_time");
        this.canClaim = js.getBoolean("can_claim", false);
    }
}
