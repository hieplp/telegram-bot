package dev.hieplp.telegram.bot.cexp.handle.impl;

import dev.hieplp.telegram.bot.cexp.config.Profile;
import dev.hieplp.telegram.bot.cexp.handle.CexpHandler;
import dev.hieplp.telegram.bot.cexp.service.CexpService;
import dev.hieplp.telegram.bot.cexp.service.impl.CexpServiceImpl;
import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class CexpHandlerImpl extends BaseHandler implements CexpHandler {

    private final CexpService service;

    public CexpHandlerImpl(Vertx vertx) {
        super(vertx);
        service = new CexpServiceImpl(vertx);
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

    @Override
    public void handleClaimTasks(Message<String> msg) {
        log.info("Handle profile claim tasks: {}", msg.body());
        service.claimTasks(msg.body());
        success(msg);
    }
}
