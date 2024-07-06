package dev.hieplp.telegram.bot.cedex.handle.impl;

import dev.hieplp.telegram.bot.cedex.config.Profile;
import dev.hieplp.telegram.bot.cedex.handle.CedexHandler;
import dev.hieplp.telegram.bot.cedex.service.CedexService;
import dev.hieplp.telegram.bot.cedex.service.impl.CedexServiceImpl;
import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class CedexHandlerImpl extends BaseHandler implements CedexHandler {

    private final CedexService service;

    public CedexHandlerImpl(Vertx vertx) {
        super(vertx);
        service = new CedexServiceImpl(vertx);
    }

    @Override
    public void handleRegister(Message<List<Profile>> msg) {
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
