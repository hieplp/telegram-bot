package dev.hieplp.telegram.bot.moonberg.handler.impl;

import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.moonberg.config.Profile;
import dev.hieplp.telegram.bot.moonberg.handler.MoonbergHandler;
import dev.hieplp.telegram.bot.moonberg.service.MoonbergService;
import dev.hieplp.telegram.bot.moonberg.service.impl.MoonbergServiceImpl;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class MoonbergHandlerImpl extends BaseHandler implements MoonbergHandler {

    private final MoonbergService service;

    public MoonbergHandlerImpl(Vertx vertx) {
        super(vertx);
        this.service = new MoonbergServiceImpl(vertx);
    }

    @Override
    public void handleRegister(Message<List<Profile>> msg) {
        log.info("Handle profile register: {}", msg.body());
        this.service.register(msg.body());
        success(msg);
    }

    @Override
    public void handleClaimCheckin(Message<String> msg) {
        log.info("Handle profile claim checkin: {}", msg.body());
        this.service.checkin(msg.body());
        success(msg);
    }

}
