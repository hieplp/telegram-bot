package dev.hieplp.telegram.bot.etherdrop.common.model;

import dev.hieplp.telegram.bot.etherdrop.common.enums.OrderPeriodStatus;
import io.vertx.core.json.JsonObject;
import lombok.Data;

import java.util.Objects;

@Data
public class OrderPeriod {

    private String id;
    private String orderId;
    private String status;
    private long secondsToFinish;

    public OrderPeriod(JsonObject js) {
        // Period
        var period = js.getJsonObject("period");
        this.id = period.getString("id");

        // Order
        var order = js.getJsonObject("order");
        if (Objects.nonNull(order)) {
            this.orderId = order.getString("id");
            this.status = order.getString("status");
            this.secondsToFinish = order.getLong("secondsToFinish", 0L);
        } else {
            this.orderId = "";
            this.status = OrderPeriodStatus.UN_KNOWN;
            this.secondsToFinish = 0L;
        }
    }

}
