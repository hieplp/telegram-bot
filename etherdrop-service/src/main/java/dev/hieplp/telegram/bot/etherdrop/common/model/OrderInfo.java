package dev.hieplp.telegram.bot.etherdrop.common.model;

import io.vertx.core.json.JsonObject;
import lombok.Data;

import java.util.List;

@Data
public class OrderInfo {

    private List<OrderPeriod> periods;

    public OrderInfo(JsonObject js) {
        // Periods
        var periods = js.getJsonArray("periods");
        this.periods = periods.stream()
                .map(JsonObject.class::cast)
                .map(OrderPeriod::new)
                .toList();
    }
}
