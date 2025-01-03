package dev.hieplp.telegram.bot.uxuy.producer;

import dev.hieplp.telegram.bot.common.producer.BaseProducer;
import io.vertx.ext.web.RoutingContext;

public interface ProfileProducer extends BaseProducer {
    void update(RoutingContext ctx);
}
