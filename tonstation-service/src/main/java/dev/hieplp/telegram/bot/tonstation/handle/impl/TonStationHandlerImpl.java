package dev.hieplp.telegram.bot.tonstation.handle.impl;

import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.tonstation.handle.TonStationHandler;
import dev.hieplp.telegram.bot.tonstation.service.TonStationService;
import dev.hieplp.telegram.bot.tonstation.service.impl.TonStationServiceImpl;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class TonStationHandlerImpl extends BaseHandler implements TonStationHandler {

    private final TonStationService service;

    public TonStationHandlerImpl(Vertx vertx) {
        super(vertx);
        service = new TonStationServiceImpl(vertx);
    }

    @Override
    public void handleRegister(Message<String> msg) {
        log.info("Handle profile register: {}", msg.body());
        service.register(msg.body());
        success(msg);
    }

    @Override
    public void handleFarm(Message<String> msg) {
        log.info("Handle profile farm: {}", msg.body());
        this.service.farm(msg.body());
        super.success(msg);
    }

    @Override
    public void handleClaimTasks(Message<String> msg) {
        log.info("Handle profile claim tasks: {}", msg.body());
        service.claimTasks(msg.body());
        success(msg);
    }
}
