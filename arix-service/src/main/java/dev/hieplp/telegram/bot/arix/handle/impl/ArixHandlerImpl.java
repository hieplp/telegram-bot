package dev.hieplp.telegram.bot.arix.handle.impl;

import dev.hieplp.telegram.bot.arix.config.Profile;
import dev.hieplp.telegram.bot.arix.handle.ArixHandler;
import dev.hieplp.telegram.bot.arix.service.ArixService;
import dev.hieplp.telegram.bot.arix.service.impl.ArixServiceImpl;
import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class ArixHandlerImpl extends BaseHandler implements ArixHandler {

    private final ArixService service;

    public ArixHandlerImpl(Vertx vertx) {
        super(vertx);
        service = new ArixServiceImpl(vertx);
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
