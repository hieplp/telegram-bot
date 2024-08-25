package dev.hieplp.telegram.bot.tondrips.verticle;

import dev.hieplp.telegram.bot.common.verticle.BaseVerticle;
import io.vertx.core.Promise;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class MainVerticle extends BaseVerticle {
    @Override
    public void start(Promise<Void> startPromise) {
        log.info("Start main verticle with config: {}", config());
        initProxy(vertx.eventBus())
                .onSuccess((initRes) -> {
                    log.debug("Init proxy successfully");
                    deployWorker(TondripsVerticle.class, getDefaultDeploymentOptions())
                            .onSuccess(id -> startPromise.complete())
                            .onFailure(startPromise::fail);
                })
                .onFailure(startPromise::fail);
    }
}
