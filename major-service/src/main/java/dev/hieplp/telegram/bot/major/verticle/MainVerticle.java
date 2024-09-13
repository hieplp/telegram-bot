package dev.hieplp.telegram.bot.major.verticle;

import dev.hieplp.telegram.bot.common.verticle.BaseVerticle;
import io.vertx.core.Promise;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class MainVerticle extends BaseVerticle {
    @Override
    public void start(Promise<Void> startPromise) throws Exception {
        log.info("Start main verticle with config: {}", config());
        initConfig()
                .onSuccess((initRes) -> {
                    log.info("Config initialized: {}", initRes);
                    deployWorker(MajorVerticle.class, getDefaultDeploymentOptions())
                            .onSuccess(id -> startPromise.complete())
                            .onFailure(startPromise::fail);
                })
                .onFailure(startPromise::fail);
    }
}
