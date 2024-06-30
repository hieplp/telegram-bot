package dev.hieplp.telegram.bot.common.util;

import io.vertx.core.json.JsonObject;

import java.time.Duration;

public class CexUtil {

    private static final String FARM_STARTED_AT = "farmStartedAt";

    private static final String REASON = "reason";

    public static Long getFarmEndedAt(JsonObject data, Long defaultFarmEndedAt) {
        if (!data.containsKey(FARM_STARTED_AT)) {
            return defaultFarmEndedAt;
        }

        var farmStartedAt = data.getString(FARM_STARTED_AT);
        var farmStartedAtMillis = TimeUtil.toMillis(farmStartedAt);
        return farmStartedAtMillis + Duration.ofMinutes(4 * 60).toMillis();
    }

    public static Integer getAvailableTaps(JsonObject data) {
        return data.getInteger("availableTaps", 0);
    }

    public static Boolean isFarmStarted(JsonObject body) {
        var data = body.getJsonObject("data");
        if (!data.containsKey(REASON)) {
            return true;
        }
        var reason = data.getString(REASON);
        return reason.contains("start");
    }
}
