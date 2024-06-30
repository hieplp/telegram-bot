package dev.hieplp.telegram.bot.verticle;

import dev.hieplp.telegram.bot.common.annotation.Verticle;
import dev.hieplp.telegram.bot.common.constant.CexpEvent;
import dev.hieplp.telegram.bot.common.enums.VerticleType;
import dev.hieplp.telegram.bot.handler.impl.CexpHandlerImpl;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.Promise;
import io.vertx.core.json.JsonArray;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Verticle(
        type = VerticleType.WORKER,
        configuration = "cexpConfig"
)
public class CexpVerticle extends AbstractVerticle {
    @Override
    public void start(Promise<Void> startPromise) throws Exception {
        log.info("Start CEXP Verticle...");

        final var handler = new CexpHandlerImpl(vertx);

        final var eventBus = vertx.eventBus();

        eventBus.<JsonArray>consumer(CexpEvent.REGISTER)
                .handler(handler::register);

        eventBus.<String>consumer(CexpEvent.CLAIM)
                .handler(handler::claim);

        startPromise.complete();
    }
}
