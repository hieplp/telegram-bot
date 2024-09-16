package dev.hieplp.telegram.bot.clayton.handle.impl;

import dev.hieplp.telegram.bot.clayton.handle.ClaytonHandler;
import dev.hieplp.telegram.bot.clayton.service.ClaytonService;
import dev.hieplp.telegram.bot.clayton.service.impl.ClaytonServiceImpl;
import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ClaytonHandlerImpl extends BaseHandler implements ClaytonHandler {

    private final ClaytonService service;

    public ClaytonHandlerImpl(Vertx vertx) {
        super(vertx);
        service = new ClaytonServiceImpl(vertx);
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

    @Override
    public void handleCheckin(Message<String> msg) {
        log.info("Handle profile checkin: {}", msg.body());
        this.service.checkin(msg.body());
        success(msg);
    }

    @Override
    public void handlePlayGame512(Message<String> msg) {
        log.info("Handle profile play game 512: {}", msg.body());
        this.service.playGame512(msg.body());
        success(msg);
    }
}
