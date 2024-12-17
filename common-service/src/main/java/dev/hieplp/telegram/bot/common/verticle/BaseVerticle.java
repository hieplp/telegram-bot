package dev.hieplp.telegram.bot.common.verticle;

import dev.hieplp.telegram.bot.common.constants.ConfigName;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.DeploymentOptions;
import io.vertx.core.Future;
import io.vertx.core.ThreadingModel;
import lombok.extern.slf4j.Slf4j;

import static dev.hieplp.telegram.bot.common.service.impl.ConfigServiceImpl.CONF_API_HOST;
import static dev.hieplp.telegram.bot.common.service.impl.ConfigServiceImpl.CONF_API_TOKEN;

@Slf4j
public abstract class BaseVerticle extends AbstractVerticle {

    protected Future<Void> initConfig() {
        log.info("Init config");
        CONF_API_HOST = config().getString(ConfigName.CONF_API_HOST, "https://api-airdrop.hieplp.dev");
        CONF_API_TOKEN = config().getString(ConfigName.CONF_API_TOKEN, "");
        return Future.succeededFuture();
    }

    protected DeploymentOptions getDefaultDeploymentOptions() {
        return new DeploymentOptions()
                .setConfig(config())
                .setThreadingModel(ThreadingModel.VIRTUAL_THREAD)
                .setWorkerPoolSize(4);
    }

    protected Future<String> deployWorker(Class<?> clazz, DeploymentOptions options) {
        return vertx.deployVerticle(clazz.getName(), options);
    }
}
