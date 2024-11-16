package dev.hieplp.telegram.bot.cryptorank;

import dev.hieplp.telegram.bot.common.exception.EmptyConfigException;
import dev.hieplp.telegram.bot.common.verticle.BaseVerticle;
import dev.hieplp.telegram.bot.cryptorank.verticle.GameVerticle;
import io.vertx.core.Promise;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class Application extends BaseVerticle {

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Lifecycle
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void start(Promise<Void> startPromise) {
        log.info("Starting cryptorank-service...");

        // Check if config is empty
        if (config().isEmpty()) {
            log.error("Config is empty");
            throw new EmptyConfigException();
        }

        // Deploy worker verticle
        var deploymentOptions = getDefaultDeploymentOptions();
        deployWorker(GameVerticle.class, deploymentOptions)
                .onSuccess(id -> {
                    log.debug("Deployed verticle with id: {}", id);
                    startPromise.complete();
                })
                .onFailure(startPromise::fail);
    }
}
