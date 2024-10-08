package dev.hieplp.telegram.bot.notpixel.handle.impl;

import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.notpixel.handle.NotPixelHandler;
import dev.hieplp.telegram.bot.notpixel.service.NotPixelService;
import dev.hieplp.telegram.bot.notpixel.service.impl.NotPixelServiceImpl;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class NotPixelHandlerImpl extends BaseHandler implements NotPixelHandler {

    private final NotPixelService service;

    public NotPixelHandlerImpl(Vertx vertx) {
        super(vertx);
        service = new NotPixelServiceImpl(vertx);
    }

    @Override
    public void handleRegister(Message<String> msg) {
        log.info("Handle profile register: {}", msg.body());
        service.register(msg.body());
        success(msg);
    }

    @Override
    public void handleMine(Message<String> msg) {
        log.info("Handle profile mine: {}", msg.body());
        this.service.mine(msg.body());
        super.success(msg);
    }

    @Override
    public void handleClaim(Message<String> msg) {
        log.info("Handle profile claim: {}", msg.body());
        service.claimCoin(msg.body());
        success(msg);
    }

    @Override
    public void handleClaimTasks(Message<String> msg) {
        log.info("Handle profile claim tasks: {}", msg.body());
        service.claimTasks(msg.body());
        success(msg);
    }
}
