package dev.hieplp.telegram.bot.frogfarm.common.model;

import io.vertx.core.json.JsonObject;
import lombok.Data;

import java.time.Duration;
import java.time.LocalDate;

@Data
public class CheckInInfo {
    private String id;
    private long coins;
    private int day;
    private String bonusDate;

    public CheckInInfo(JsonObject data) {
        var bonus = data.getJsonObject("day_bonus");
        this.id = bonus.getString("id");
        this.coins = bonus.getLong("coins", 0L);
        this.day = bonus.getInteger("day", 0);

        //
        this.bonusDate = data.getString("bonus_date");
    }

    public boolean canClaim() {
        // Check if bonus date is today.
        // Bonus date is in format yyyy-MM-dd HH:mm:ss
        var t = LocalDate.now().toString();
        return !bonusDate.startsWith(LocalDate.now().toString());
    }

    public long getNextCheckInAt() {
        return System.currentTimeMillis() + Duration.ofDays(1).toMillis();
    }
}
