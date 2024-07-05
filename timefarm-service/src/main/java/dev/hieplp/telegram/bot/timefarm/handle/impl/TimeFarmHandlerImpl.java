package dev.hieplp.telegram.bot.timefarm.handle.impl;

import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.timefarm.config.Profile;
import dev.hieplp.telegram.bot.timefarm.handle.TimeFarmHandler;
import dev.hieplp.telegram.bot.timefarm.service.TimeFarmService;
import dev.hieplp.telegram.bot.timefarm.service.impl.TimeFarmServiceImpl;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class TimeFarmHandlerImpl extends BaseHandler implements TimeFarmHandler {

    private final TimeFarmService service;

    public TimeFarmHandlerImpl(Vertx vertx) {
        super(vertx);
        service = new TimeFarmServiceImpl(vertx);
    }

    @Override
    public void handleRegister(Message<List<Profile>> msg) {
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
}
