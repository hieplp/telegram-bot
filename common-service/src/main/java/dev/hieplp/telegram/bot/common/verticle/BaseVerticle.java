package dev.hieplp.telegram.bot.common.verticle;

import dev.hieplp.telegram.bot.common.constants.ConfigName;
import dev.hieplp.telegram.bot.common.constants.ProxyEvent;
import dev.hieplp.telegram.bot.common.handler.impl.ProxyHandlerImpl;
import dev.hieplp.telegram.bot.common.model.BaseProxy;
import io.vertx.core.*;
import io.vertx.core.eventbus.EventBus;
import io.vertx.core.json.JsonArray;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public abstract class BaseVerticle extends AbstractVerticle {

    public static Map<String, BaseProxy> PROXIES = new ConcurrentHashMap<>();

    protected Future<Void> initProxy(EventBus eb) {
        log.info("Init proxy");
        consumerProxy(eb);
        return producerProxy(eb);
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

    private void consumerProxy(EventBus eb) {
        log.info("Consumer proxy event");

        final var handler = new ProxyHandlerImpl(vertx);

        eb.<JsonArray>consumer(ProxyEvent.REGISTER)
                .handler(handler::handleRegister);
        log.debug("Registered consumer for event: {} successfully", ProxyEvent.REGISTER);
    }

    private Future<Void> producerProxy(EventBus eb) {
        log.info("Producer proxy event");

        final var proxyConfig = config().getJsonArray(ConfigName.PROXIES);
        log.debug("Loaded proxy config: {}", proxyConfig);

        var promise = Promise.<Void>promise();
        eb.request(ProxyEvent.REGISTER, proxyConfig)
                .onSuccess(message -> {
                    log.debug("Register proxies successfully");
                    promise.complete();
                })
                .onFailure(throwable -> {
                    log.error("Send message failed", throwable);
                    promise.fail(throwable);
                });

        return promise.future();
    }
}
