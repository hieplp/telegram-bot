package dev.hieplp.telegram.bot.arena.handler.impl;

import dev.hieplp.telegram.bot.arena.config.Profile;
import dev.hieplp.telegram.bot.arena.handler.ArenaHandler;
import dev.hieplp.telegram.bot.arena.service.ArenaService;
import dev.hieplp.telegram.bot.arena.service.impl.ArenaServiceImpl;
import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class ArenaHandlerImpl extends BaseHandler implements ArenaHandler {

    private final ArenaService service;

    public ArenaHandlerImpl(Vertx vertx) {
        super(vertx);
        service = new ArenaServiceImpl(vertx);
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
