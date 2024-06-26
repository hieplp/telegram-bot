package dev.hieplp.telegram.bot.verticle;

import dev.hieplp.telegram.bot.common.annotation.Verticle;
import dev.hieplp.telegram.bot.common.constant.BlumEvent;
import dev.hieplp.telegram.bot.common.enums.VerticleType;
import dev.hieplp.telegram.bot.handler.BlumHandler;
import dev.hieplp.telegram.bot.handler.impl.BlumHandlerImpl;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.Promise;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Verticle(
        type = VerticleType.WORKER,
        configuration = "blumConfig"
)
public class BlumVerticle extends AbstractVerticle {

    @Override
    public void start(Promise<Void> startPromise) throws Exception {
        log.info("Starting Blum verticle...");

        final BlumHandler blumHandler = new BlumHandlerImpl(vertx);
        final var eventBus = vertx.eventBus();

        eventBus.<JsonObject>consumer(BlumEvent.SOLVE_TASK)
                .handler(blumHandler::solveTask);

        eventBus.<JsonObject>consumer(BlumEvent.PLAY)
                .handler(blumHandler::play);

        eventBus.<JsonObject>consumer(BlumEvent.CLAIM)
                .handler(blumHandler::claim);

        log.info("Blum verticle started");
        startPromise.complete();
    }
}
