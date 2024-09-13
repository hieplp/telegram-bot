package dev.hieplp.telegram.bot.agent301.handle.impl;

import dev.hieplp.telegram.bot.agent301.handle.Agent301Handler;
import dev.hieplp.telegram.bot.agent301.service.Agent301Service;
import dev.hieplp.telegram.bot.agent301.service.impl.Agent301ServiceImpl;
import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class Agent301HandlerImpl extends BaseHandler implements Agent301Handler {

    private final Agent301Service service;

    public Agent301HandlerImpl(Vertx vertx) {
        super(vertx);
        service = new Agent301ServiceImpl(vertx);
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
    public void handleClaimTasks(Message<String> msg) {
        log.info("Handle profile claim tasks: {}", msg.body());
        this.service.claimTasks(msg.body());
        success(msg);
    }
}
