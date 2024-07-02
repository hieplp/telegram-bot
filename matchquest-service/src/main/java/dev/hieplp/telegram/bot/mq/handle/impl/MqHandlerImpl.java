package dev.hieplp.telegram.bot.mq.handle.impl;

import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.common.util.JsonUtil;
import dev.hieplp.telegram.bot.mq.config.Profile;
import dev.hieplp.telegram.bot.mq.handle.MqHandler;
import dev.hieplp.telegram.bot.mq.service.MqService;
import dev.hieplp.telegram.bot.mq.service.impl.MqServiceImpl;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import io.vertx.core.json.JsonArray;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class MqHandlerImpl extends BaseHandler implements MqHandler {

    private final MqService service;

    public MqHandlerImpl(Vertx vertx) {
        super(vertx);
        service = new MqServiceImpl(vertx);
    }

    @Override
    public void handleRegister(Message<JsonArray> msg) {
        log.info("Handle profile register");
        log.debug("Handle profile register: {}", msg.body());
        service.register(JsonUtil.fromJsonArray(msg.body(), Profile.class));
        success(msg);
    }

    @Override
    public void handleClaim(Message<String> msg) {
        log.info("Handle profile claim");
        log.debug("Handle profile claim: {}", msg.body());
        service.claim(msg.body());
        success(msg);
    }
}
