package dev.hieplp.telegram.bot.onus.handle.impl;

import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.onus.config.Profile;
import dev.hieplp.telegram.bot.onus.handle.OnusHandler;
import dev.hieplp.telegram.bot.onus.service.OnusService;
import dev.hieplp.telegram.bot.onus.service.impl.OnusServiceImpl;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class OnusHandlerImpl extends BaseHandler implements OnusHandler {

    private final OnusService service;

    public OnusHandlerImpl(Vertx vertx) {
        super(vertx);
        service = new OnusServiceImpl(vertx);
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
