package dev.hieplp.telegram.bot.tothemoon.verticle;

import dev.hieplp.telegram.bot.common.verticle.BaseVerticle;
import io.vertx.core.Promise;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class MainVerticle extends BaseVerticle {
    @Override
    public void start(Promise<Void> startPromise) throws Exception {
        log.info("Start main verticle with config: {}", config());
        initProxy(vertx.eventBus())
                .onSuccess((initRes) -> {
                    log.debug("Init proxy successfully");
                    deployWorker(ToTheMoonVerticle.class, getDefaultDeploymentOptions())
                            .onSuccess(id -> startPromise.complete())
                            .onFailure(startPromise::fail);
                })
                .onFailure(startPromise::fail);
    }
}
