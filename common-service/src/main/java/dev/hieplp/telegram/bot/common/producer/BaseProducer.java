package dev.hieplp.telegram.bot.common.producer;

import io.vertx.core.eventbus.EventBus;

public interface BaseProducer {
    void init(EventBus eb);
}
