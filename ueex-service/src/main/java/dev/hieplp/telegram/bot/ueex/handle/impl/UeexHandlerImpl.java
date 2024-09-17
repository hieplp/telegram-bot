package dev.hieplp.telegram.bot.ueex.handle.impl;

import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.ueex.handle.UeexHandler;
import dev.hieplp.telegram.bot.ueex.service.UeexService;
import dev.hieplp.telegram.bot.ueex.service.impl.UeexServiceImpl;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class UeexHandlerImpl extends BaseHandler implements UeexHandler {

    private final UeexService service;

    public UeexHandlerImpl(Vertx vertx) {
        super(vertx);
        service = new UeexServiceImpl(vertx);
    }

    @Override
    public void handleRegister(Message<String> msg) {
        log.info("Handle profile register: {}", msg.body());
        service.register(msg.body());
        success(msg);
    }

    @Override
    public void handleClaim(Message<String> msg) {
        log.info("Handle profile claim: {}", msg.body());
        service.claim(msg.body());
        success(msg);
    }
}
