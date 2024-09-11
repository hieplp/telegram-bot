package dev.hieplp.telegram.bot.common.util;

import dev.hieplp.telegram.bot.common.model.CommonConfig;
import io.vertx.core.Vertx;
import io.vertx.ext.web.Router;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class VerticleUtil {

    public static final String EVENT_REGISTER = "register";

    public static void startApi(Vertx vertx, CommonConfig config) {
        var server = vertx.createHttpServer();
        var router = Router.router(vertx);
        router.get("/reload").handler(ctx -> {
            log.info("Reload config");
            vertx.eventBus().send(EVENT_REGISTER, config.getGameId());
            ctx.response().end("Reload config");
        });
        server
                .requestHandler(router)
                .listen(8080)
                .onSuccess(serverRes -> log.info("Web server started on port 8080"))
                .onFailure(err -> log.error("Failed to start web server", err));
    }
}
