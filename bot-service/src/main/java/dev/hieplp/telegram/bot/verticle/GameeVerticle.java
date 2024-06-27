package dev.hieplp.telegram.bot.verticle;

import dev.hieplp.telegram.bot.common.annotation.Verticle;
import dev.hieplp.telegram.bot.common.constant.GameeEvent;
import dev.hieplp.telegram.bot.common.enums.VerticleType;
import dev.hieplp.telegram.bot.handler.GameeHandler;
import dev.hieplp.telegram.bot.handler.impl.GameeHandlerImpl;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.Promise;
import io.vertx.core.json.JsonArray;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Verticle(
        type = VerticleType.WORKER,
        configuration = "gameeConfig"
)
public class GameeVerticle extends AbstractVerticle {
    @Override
    public void start(Promise<Void> startPromise) throws Exception {
        log.info("Starting Gamee verticle...");

        final GameeHandler handler = new GameeHandlerImpl(vertx);

        final var eventBus = vertx.eventBus();

        eventBus.<JsonArray>consumer(GameeEvent.REGISTER)
                .handler(handler::register);

        eventBus.<String>consumer(GameeEvent.CLAIM)
                .handler(handler::claim);

        startPromise.complete();
    }
}
