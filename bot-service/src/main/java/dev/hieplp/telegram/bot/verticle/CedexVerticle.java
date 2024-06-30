package dev.hieplp.telegram.bot.verticle;

import dev.hieplp.telegram.bot.common.annotation.Verticle;
import dev.hieplp.telegram.bot.common.constant.CedexEvent;
import dev.hieplp.telegram.bot.common.enums.VerticleType;
import dev.hieplp.telegram.bot.handler.impl.CedexHandlerImpl;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.Promise;
import io.vertx.core.json.JsonArray;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Verticle(
        type = VerticleType.WORKER,
        configuration = "cedexConfig"
)
public class CedexVerticle extends AbstractVerticle {
    @Override
    public void start(Promise<Void> startPromise) throws Exception {
        log.info("Starting CEDEX verticle...");

        final var handler = new CedexHandlerImpl(vertx);

        final var eventBus = vertx.eventBus();

        eventBus.<JsonArray>consumer(CedexEvent.REGISTER)
                .handler(handler::register);

        eventBus.<String>consumer(CedexEvent.CLAIM)
                .handler(handler::claim);

        startPromise.complete();
    }
}
