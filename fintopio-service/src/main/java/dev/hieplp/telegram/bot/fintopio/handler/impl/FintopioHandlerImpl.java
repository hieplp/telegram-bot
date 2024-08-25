package dev.hieplp.telegram.bot.fintopio.handler.impl;

import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.fintopio.config.Profile;
import dev.hieplp.telegram.bot.fintopio.handler.FintopioHandler;
import dev.hieplp.telegram.bot.fintopio.service.FintopioService;
import dev.hieplp.telegram.bot.fintopio.service.impl.FintopioServiceImpl;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class FintopioHandlerImpl extends BaseHandler implements FintopioHandler {

    private final FintopioService service;

    public FintopioHandlerImpl(Vertx vertx) {
        super(vertx);
        this.service = new FintopioServiceImpl(vertx);
    }

    @Override
    public void handleRegister(Message<List<Profile>> msg) {
        log.info("Handle profile register: {}", msg.body());
        this.service.register(msg.body());
        success(msg);
    }

    @Override
    public void handleClaimMining(Message<String> msg) {
        log.info("Handle profile claim mining: {}", msg.body());
        this.service.claim(msg.body());
        success(msg);
    }

    @Override
    public void handleClaimCheckin(Message<String> msg) {
        log.info("Handle profile claim checkin: {}", msg.body());
        this.service.claimCheckin(msg.body());
        success(msg);
    }
}
