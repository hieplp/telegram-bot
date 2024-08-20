package dev.hieplp.telegram.bot.mq.handle.impl;

import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.mq.config.Profile;
import dev.hieplp.telegram.bot.mq.handle.MqHandler;
import dev.hieplp.telegram.bot.mq.service.MqService;
import dev.hieplp.telegram.bot.mq.service.impl.MqServiceImpl;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class MqHandlerImpl extends BaseHandler implements MqHandler {

    private final MqService service;

    public MqHandlerImpl(Vertx vertx) {
        super(vertx);
        service = new MqServiceImpl(vertx);
    }

    @Override
    public void handleRegister(Message<List<Profile>> msg) {
        log.info("Handle profile register");
        log.debug("Handle profile register: {}", msg.body());
        service.register(msg.body());
        success(msg);
    }

    @Override
    public void handleClaim(Message<String> msg) {
        log.info("Handle profile claim");
        log.debug("Handle profile claim: {}", msg.body());
        service.claim(msg.body());
        success(msg);
    }

    @Override
    public void handleClaimGames(Message<String> msg) {
        log.info("Handle profile play games with id: {}", msg.body());
        service.claimGames(msg.body());
        success(msg);
    }
}
