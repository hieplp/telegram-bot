package dev.hieplp.telegram.bot.handler.impl;

import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.common.model.CedexProfile;
import dev.hieplp.telegram.bot.common.util.JsonUtil;
import dev.hieplp.telegram.bot.handler.CedexHandler;
import dev.hieplp.telegram.bot.service.CedexService;
import dev.hieplp.telegram.bot.service.impl.CedexServiceImpl;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import io.vertx.core.json.JsonArray;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CedexHandlerImpl extends BaseHandler implements CedexHandler {

    private final CedexService service;

    public CedexHandlerImpl(Vertx vertx) {
        super(vertx);
        this.service = new CedexServiceImpl(vertx);
    }

    @Override
    public void register(Message<JsonArray> msg) {
        log.debug("Registering CEDEX with data: {}", msg.body());
        service.register(JsonUtil.fromJsonArray(msg.body(), CedexProfile.class));
        success(msg);
    }

    @Override
    public void claim(Message<String> msg) {
        log.debug("Claiming CEDEX with data: {}", msg.body());
        service.claim(msg.body());
        success(msg);
    }
}
