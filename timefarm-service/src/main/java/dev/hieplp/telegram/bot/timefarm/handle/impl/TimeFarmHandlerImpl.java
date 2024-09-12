package dev.hieplp.telegram.bot.timefarm.handle.impl;

import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.timefarm.handle.TimeFarmHandler;
import dev.hieplp.telegram.bot.timefarm.service.TimeFarmService;
import dev.hieplp.telegram.bot.timefarm.service.impl.TimeFarmServiceImpl;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class TimeFarmHandlerImpl extends BaseHandler implements TimeFarmHandler {

    private final TimeFarmService service;

    public TimeFarmHandlerImpl(Vertx vertx) {
        super(vertx);
        service = new TimeFarmServiceImpl(vertx);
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
    public void handleUpgradeLevel(Message<String> msg) {
        log.info("Handle profile upgrade level: {}", msg.body());
        this.service.upgradeLevel(msg.body());
        success(msg);
    }

    @Override
    public void handleClaimTasks(Message<String> msg) {
        log.info("Handle profile claim tasks: {}", msg.body());
        this.service.claimTasks(msg.body());
        success(msg);
    }
}
