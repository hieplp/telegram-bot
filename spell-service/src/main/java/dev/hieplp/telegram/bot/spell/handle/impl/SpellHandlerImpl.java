package dev.hieplp.telegram.bot.spell.handle.impl;

import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.spell.config.Profile;
import dev.hieplp.telegram.bot.spell.handle.SpellHandler;
import dev.hieplp.telegram.bot.spell.service.SpellService;
import dev.hieplp.telegram.bot.spell.service.impl.SpellServiceImpl;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class SpellHandlerImpl extends BaseHandler implements SpellHandler {

    private final SpellService service;

    public SpellHandlerImpl(Vertx vertx) {
        super(vertx);
        service = new SpellServiceImpl(vertx);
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
