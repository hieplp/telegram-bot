package dev.hieplp.telegram.bot.common.verticle;

import dev.hieplp.telegram.bot.common.constants.ConfigName;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.Future;
import io.vertx.core.eventbus.EventBus;

import java.time.Duration;

public abstract class WorkerVerticle extends AbstractVerticle {

    protected abstract Future<Void> consumer(EventBus eb);

    protected abstract Future<Void> producer(EventBus eb);

    protected Long getDelay() {
        var durationInMinutes = config().getInteger(ConfigName.DURATION_IN_MINUTES, 60);
        return Duration.ofSeconds(durationInMinutes).toMillis();
    }

    protected Boolean runInstantly() {
        return config().getBoolean(ConfigName.RUN_INSTANTLY, false);
    }
}
