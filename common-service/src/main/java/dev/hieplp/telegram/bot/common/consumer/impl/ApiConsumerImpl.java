package dev.hieplp.telegram.bot.common.consumer.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.common.consumer.ApiConsumer;
import dev.hieplp.telegram.bot.common.model.CommonConfig;
import io.vertx.core.Handler;
import io.vertx.core.Vertx;
import io.vertx.core.http.HttpMethod;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.RoutingContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class ApiConsumerImpl implements ApiConsumer {

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Private fields
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private final Vertx vertx;

    private Router router;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Router
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public ApiConsumer initRouter(CommonConfig config, String reloadEvent) {
        log.info("Initializing router...");
        router = Router.router(vertx);

        // Handle reload
        router.get("/reload").handler(ctx -> handleReload(ctx, config, reloadEvent));
        log.debug("Reload endpoint initialized");

        log.info("Router initialized");
        return this;
    }

    @Override
    public ApiConsumer addRoute(HttpMethod method, String path, Handler<RoutingContext> handler) {
        log.info("Adding route: {} {}", method, path);
        this.router.route(method, path).handler(handler);
        return this;
    }

    private void handleReload(RoutingContext ctx, CommonConfig config, String reloadEvent) {
        log.info("Reload config");
        vertx.eventBus().send(reloadEvent, config.getGameId());
        ctx.response().end("Reload config");
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Start
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void start() {
        log.info("Consuming API...");
        var server = vertx.createHttpServer();
        server
                .requestHandler(router)
                .listen(8080)
                .onSuccess(res -> log.info("API server started on port 8080"))
                .onFailure(err -> log.error("Failed to start web server", err));
    }

}
