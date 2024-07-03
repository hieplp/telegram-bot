package dev.hieplp.telegram.bot.arena.handler.impl;

import dev.hieplp.telegram.bot.arena.config.Profile;
import dev.hieplp.telegram.bot.arena.handler.ArenaHandler;
import dev.hieplp.telegram.bot.arena.service.ArenaService;
import dev.hieplp.telegram.bot.arena.service.impl.ArenaServiceImpl;
import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.common.util.JsonUtil;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import io.vertx.core.json.JsonArray;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ArenaHandlerImpl extends BaseHandler implements ArenaHandler {

    private final ArenaService service;

    public ArenaHandlerImpl(Vertx vertx) {
        super(vertx);
        service = new ArenaServiceImpl(vertx);
    }

    @Override
    public void handleRegister(Message<JsonArray> msg) {
        log.info("Handle profile register");
        log.debug("Handle profile register: {}", msg.body());
        service.register(JsonUtil.fromJsonArray(msg.body(), Profile.class));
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
