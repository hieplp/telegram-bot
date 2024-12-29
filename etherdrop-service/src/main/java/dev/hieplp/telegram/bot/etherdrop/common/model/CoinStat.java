package dev.hieplp.telegram.bot.etherdrop.common.model;

import io.vertx.core.json.JsonObject;
import lombok.Data;

@Data
public class CoinStat {
    private float change1h;
    private float change4h;
    private float change12h;

    public CoinStat(JsonObject js) {
        var coin = js.getJsonObject("coin");
        var change = coin.getJsonObject("change");
        this.change1h = change.getFloat("1H", 0.0f);
        this.change4h = change.getFloat("4H", 0.0f);
        this.change12h = change.getFloat("12H", 0.0f);
    }
}
