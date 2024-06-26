package dev.hieplp.telegram.bot.verticle;

import dev.hieplp.telegram.bot.common.annotation.Verticle;
import dev.hieplp.telegram.bot.common.constant.PocketFiEvent;
import dev.hieplp.telegram.bot.common.enums.VerticleType;
import dev.hieplp.telegram.bot.handler.PocketFiHandler;
import dev.hieplp.telegram.bot.handler.impl.PocketFiHandlerImpl;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.Promise;
import io.vertx.core.json.JsonArray;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Verticle(
        type = VerticleType.WORKER,
        configuration = "pocketConfig"
)
public class PocketFiVerticle extends AbstractVerticle {
    @Override
    public void start(Promise<Void> startPromise) throws Exception {
        log.info("Starting PocketFi verticle...");

        final PocketFiHandler pocketFiHandler = new PocketFiHandlerImpl(vertx);

        final var eventBus = vertx.eventBus();

        eventBus.<JsonArray>consumer(PocketFiEvent.REGISTER)
                .handler(pocketFiHandler::register);

        eventBus.<String>consumer(PocketFiEvent.CLAIM)
                .handler(pocketFiHandler::claim);

        startPromise.complete();
    }
}
