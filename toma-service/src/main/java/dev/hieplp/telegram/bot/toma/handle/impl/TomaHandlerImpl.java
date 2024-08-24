package dev.hieplp.telegram.bot.toma.handle.impl;

import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.toma.config.Profile;
import dev.hieplp.telegram.bot.toma.handle.TomaHandler;
import dev.hieplp.telegram.bot.toma.service.TomaService;
import dev.hieplp.telegram.bot.toma.service.impl.TomaServiceImpl;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class TomaHandlerImpl extends BaseHandler implements TomaHandler {

    private final TomaService service;

    public TomaHandlerImpl(Vertx vertx) {
        super(vertx);
        service = new TomaServiceImpl(vertx);
    }

    @Override
    public void handleRegister(Message<List<Profile>> msg) {
        log.info("Handle profile register: {}", msg.body());
        service.register(msg.body());
        success(msg);
    }

    @Override
    public void handleClaimFarming(Message<String> msg) {
        log.info("Handle profile claim farming: {}", msg.body());
        service.claimFarming(msg.body());
        success(msg);
    }

    @Override
    public void handleClaimCheckin(Message<String> msg) {
        log.info("Handle profile claim checkin: {}", msg.body());
        service.claimCheckin(msg.body());
        success(msg);
    }

    @Override
    public void handlePlay(Message<String> msg) {
        log.info("Handle profile play: {}", msg.body());
        service.playGame(msg.body());
        success(msg);
    }
}
