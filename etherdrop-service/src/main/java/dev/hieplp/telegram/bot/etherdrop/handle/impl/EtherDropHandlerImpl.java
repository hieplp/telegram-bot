package dev.hieplp.telegram.bot.etherdrop.handle.impl;

import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.etherdrop.handle.EtherDropHandler;
import dev.hieplp.telegram.bot.etherdrop.service.EtherDropService;
import dev.hieplp.telegram.bot.etherdrop.service.impl.EtherDropServiceImpl;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class EtherDropHandlerImpl extends BaseHandler implements EtherDropHandler {

    private final EtherDropService service;

    public EtherDropHandlerImpl(Vertx vertx) {
        super(vertx);
        service = new EtherDropServiceImpl(vertx);
    }

    @Override
    public void handleRegister(Message<String> msg) {
        log.info("Handle profile register: {}", msg.body());
        service.register(msg.body());
        success(msg);
    }

    @Override
    public void handleClaimTasks(Message<String> msg) {
        log.info("Handle profile claim tasks: {}", msg.body());
        service.claimTasks(msg.body());
        success(msg);
    }

    @Override
    public void handleCheckIn(Message<String> msg) {
        log.info("Handle profile check in: {}", msg.body());
        this.service.checkIn(msg.body());
        super.success(msg);
    }
}
