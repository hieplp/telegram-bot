package dev.hieplp.telegram.bot.common.handler.impl;

import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.common.handler.ProxyHandler;
import dev.hieplp.telegram.bot.common.model.BaseProxy;
import dev.hieplp.telegram.bot.common.service.ProxyService;
import dev.hieplp.telegram.bot.common.service.impl.ProxyServiceImpl;
import dev.hieplp.telegram.bot.common.util.JsonUtil;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import io.vertx.core.json.JsonArray;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ProxyHandlerImpl extends BaseHandler implements ProxyHandler {

    private final ProxyService proxyService;

    public ProxyHandlerImpl(Vertx vertx) {
        super(vertx);
        this.proxyService = new ProxyServiceImpl();
    }

    @Override
    public void handleRegister(Message<JsonArray> msg) {
        log.info("Handling proxy register event");
        log.debug("Handle proxy register event with message: {}", msg.body());
        proxyService.handleRegister(JsonUtil.fromJsonArray(msg.body(), BaseProxy.class));
        success(msg);
    }
}
