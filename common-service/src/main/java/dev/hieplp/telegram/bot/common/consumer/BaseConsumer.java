package dev.hieplp.telegram.bot.common.consumer;

import io.vertx.core.eventbus.EventBus;

public interface BaseConsumer {
    void init(EventBus eb);
}
