package dev.hieplp.telegram.bot.bits.handle.impl;

import dev.hieplp.telegram.bot.bits.handle.BitsHandler;
import dev.hieplp.telegram.bot.bits.service.BitsService;
import dev.hieplp.telegram.bot.bits.service.impl.BitsServiceImpl;
import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class BitsHandlerImpl extends BaseHandler implements BitsHandler {

    private final BitsService service;

    public BitsHandlerImpl(Vertx vertx) {
        super(vertx);
        service = new BitsServiceImpl(vertx);
    }

    @Override
    public void handleRegister(Message<String> msg) {
        log.info("Handle profile register: {}", msg.body());
        service.register(msg.body());
        success(msg);
    }

    @Override
    public void handleTrade(Message<String> msg) {
        log.info("Handle profile trade: {}", msg.body());
        service.trade(msg.body());
        success(msg);
    }

    @Override
    public void handleCheckIn(Message<String> msg) {
        log.info("Handle profile check in: {}", msg.body());
        service.checkIn(msg.body());
        success(msg);
    }

    @Override
    public void handleClaimTasks(Message<String> msg) {
        log.info("Handle profile claim tasks: {}", msg.body());
        service.claimTasks(msg.body());
        success(msg);
    }
}
