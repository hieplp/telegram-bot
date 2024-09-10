package dev.hieplp.telegram.bot.common.verticle;

import dev.hieplp.telegram.bot.common.constants.ConfigName;
import dev.hieplp.telegram.bot.common.model.BaseProxy;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.DeploymentOptions;
import io.vertx.core.Future;
import io.vertx.core.ThreadingModel;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static dev.hieplp.telegram.bot.common.service.impl.ConfigServiceImpl.CONF_API_HOST;

@Slf4j
public abstract class BaseVerticle extends AbstractVerticle {

    protected Future<Void> initConfig() {
        log.info("Init config");
        CONF_API_HOST = config().getString(ConfigName.CONF_API_HOST, "https://api-airdrop.hieplp.dev");
        return Future.succeededFuture();
    }

    public static Map<String, BaseProxy> PROXIES = new ConcurrentHashMap<>();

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
