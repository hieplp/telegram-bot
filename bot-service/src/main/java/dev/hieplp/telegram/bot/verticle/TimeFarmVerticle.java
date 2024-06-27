package dev.hieplp.telegram.bot.verticle;

import dev.hieplp.telegram.bot.common.annotation.Verticle;
import dev.hieplp.telegram.bot.common.constant.TimeFarmEvent;
import dev.hieplp.telegram.bot.common.enums.VerticleType;
import dev.hieplp.telegram.bot.handler.TimeFarmHandler;
import dev.hieplp.telegram.bot.handler.impl.TimeFarmHandlerImpl;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.Promise;
import io.vertx.core.json.JsonArray;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Verticle(
        type = VerticleType.WORKER,
        configuration = "timeFarmConfig"
)
public class TimeFarmVerticle extends AbstractVerticle {
    @Override
    public void start(Promise<Void> startPromise) throws Exception {
        log.info("Starting Time Farm verticle...");

        final TimeFarmHandler handler = new TimeFarmHandlerImpl(vertx);

        final var eventBus = vertx.eventBus();

        eventBus.<JsonArray>consumer(TimeFarmEvent.REGISTER)
                .handler(handler::register);

        eventBus.<String>consumer(TimeFarmEvent.CLAIM)
                .handler(handler::claim);

        startPromise.complete();
    }
}
