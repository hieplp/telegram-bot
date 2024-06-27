package dev.hieplp.telegram.bot.verticle;

import dev.hieplp.telegram.bot.common.annotation.Verticle;
import dev.hieplp.telegram.bot.common.constant.ArixEvent;
import dev.hieplp.telegram.bot.common.enums.VerticleType;
import dev.hieplp.telegram.bot.handler.ArixHandler;
import dev.hieplp.telegram.bot.handler.impl.ArixHandlerImpl;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.Promise;
import io.vertx.core.json.JsonArray;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Verticle(
        type = VerticleType.WORKER,
        configuration = "arixConfig"
)
public class ArixVerticle extends AbstractVerticle {
    @Override
    public void start(Promise<Void> startPromise) throws Exception {
        log.info("Starting Arix verticle...");

        final ArixHandler arixHandler = new ArixHandlerImpl(vertx);

        final var eventBus = vertx.eventBus();

        eventBus.<JsonArray>consumer(ArixEvent.REGISTER)
                .handler(arixHandler::register);

        eventBus.<String>consumer(ArixEvent.CLAIM)
                .handler(arixHandler::claim);

        startPromise.complete();
    }
}
