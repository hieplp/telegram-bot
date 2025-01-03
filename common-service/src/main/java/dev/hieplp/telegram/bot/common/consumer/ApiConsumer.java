package dev.hieplp.telegram.bot.common.consumer;

import dev.hieplp.telegram.bot.common.model.CommonConfig;
import io.vertx.core.Handler;
import io.vertx.core.http.HttpMethod;
import io.vertx.ext.web.RoutingContext;

public interface ApiConsumer {
    ApiConsumer initRouter(CommonConfig config, String reloadEvent);

    ApiConsumer addRoute(HttpMethod method, String path, Handler<RoutingContext> handler);

    void start();
}
