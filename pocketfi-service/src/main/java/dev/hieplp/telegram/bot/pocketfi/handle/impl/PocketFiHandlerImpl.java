package dev.hieplp.telegram.bot.pocketfi.handle.impl;

import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.pocketfi.config.Profile;
import dev.hieplp.telegram.bot.pocketfi.handle.PocketFiHandler;
import dev.hieplp.telegram.bot.pocketfi.service.PocketFiService;
import dev.hieplp.telegram.bot.pocketfi.service.impl.PocketFiServiceImpl;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class PocketFiHandlerImpl extends BaseHandler implements PocketFiHandler {

    private final PocketFiService service;

    public PocketFiHandlerImpl(Vertx vertx) {
        super(vertx);
        service = new PocketFiServiceImpl(vertx);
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
