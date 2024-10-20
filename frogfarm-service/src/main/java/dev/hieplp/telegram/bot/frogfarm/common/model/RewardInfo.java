package dev.hieplp.telegram.bot.frogfarm.common.model;

import io.vertx.core.json.JsonObject;
import lombok.Data;

import java.time.Duration;

@Data
public class RewardInfo {

    private int coinsPerHour;
    private int coinsPerHourBoosted;
    private int collectedCoins;

    public RewardInfo(JsonObject data) {
        this.coinsPerHour = data.getInteger("coins_per_hour", 0);
        this.coinsPerHourBoosted = data.getInteger("coins_per_hour_boosted", 0);
        this.collectedCoins = data.getInteger("collected_coins", 0);
    }

    public boolean canClaim() {
        return collectedCoins >= coinsPerHour;
    }

    public long getNextClaimAt() {
        var remainingCoins = coinsPerHour - collectedCoins;
        var timeLeft = (remainingCoins * 60) / coinsPerHour;
        return System.currentTimeMillis() + Duration.ofMinutes(timeLeft).toMillis();
    }
}
