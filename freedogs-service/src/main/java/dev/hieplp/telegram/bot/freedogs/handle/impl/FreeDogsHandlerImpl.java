package dev.hieplp.telegram.bot.freedogs.handle.impl;

import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.freedogs.handle.FreeDogsHandler;
import dev.hieplp.telegram.bot.freedogs.service.FreeDogsService;
import dev.hieplp.telegram.bot.freedogs.service.impl.FreeDogsServiceImpl;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class FreeDogsHandlerImpl extends BaseHandler implements FreeDogsHandler {

    private final FreeDogsService service;

    public FreeDogsHandlerImpl(Vertx vertx) {
        super(vertx);
        service = new FreeDogsServiceImpl(vertx);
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
