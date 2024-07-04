package dev.hieplp.telegram.bot.common.verticle;

import dev.hieplp.telegram.bot.common.constants.ConfigName;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.Future;
import io.vertx.core.eventbus.EventBus;

import java.time.Duration;

public abstract class WorkerVerticle<T> extends AbstractVerticle {

    protected abstract Future<Void> consumer(EventBus eb);

    protected abstract Future<Void> producer(EventBus eb, T config);

    protected Long getDelay(int minutes) {
        return Duration.ofMinutes(minutes).toMillis();
    }
}
