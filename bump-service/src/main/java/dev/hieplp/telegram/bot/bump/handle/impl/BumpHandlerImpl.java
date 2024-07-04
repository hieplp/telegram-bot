package dev.hieplp.telegram.bot.bump.handle.impl;

import dev.hieplp.telegram.bot.bump.config.Profile;
import dev.hieplp.telegram.bot.bump.handle.BumpHandler;
import dev.hieplp.telegram.bot.bump.service.BumpService;
import dev.hieplp.telegram.bot.bump.service.impl.BumpServiceImpl;
import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class BumpHandlerImpl extends BaseHandler implements BumpHandler {

    private final BumpService service;

    public BumpHandlerImpl(Vertx vertx) {
        super(vertx);
        this.service = new BumpServiceImpl(vertx);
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
}
