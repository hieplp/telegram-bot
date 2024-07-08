package dev.hieplp.telegram.bot.mozo.handle.impl;

import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.mozo.config.Profile;
import dev.hieplp.telegram.bot.mozo.handle.MozoHandler;
import dev.hieplp.telegram.bot.mozo.service.MozoService;
import dev.hieplp.telegram.bot.mozo.service.impl.MozoServiceImpl;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class MozoHandlerImpl extends BaseHandler implements MozoHandler {

    private final MozoService service;

    public MozoHandlerImpl(Vertx vertx) {
        super(vertx);
        service = new MozoServiceImpl(vertx);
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
