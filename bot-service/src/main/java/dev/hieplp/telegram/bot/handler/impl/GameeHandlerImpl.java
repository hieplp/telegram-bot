package dev.hieplp.telegram.bot.handler.impl;

import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.common.model.GameeProfile;
import dev.hieplp.telegram.bot.common.util.JsonUtil;
import dev.hieplp.telegram.bot.handler.GameeHandler;
import dev.hieplp.telegram.bot.service.GameeService;
import dev.hieplp.telegram.bot.service.impl.GameeServiceImpl;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import io.vertx.core.json.JsonArray;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class GameeHandlerImpl extends BaseHandler implements GameeHandler {

    private final GameeService service;

    public GameeHandlerImpl(Vertx vertx) {
        super(vertx);
        this.service = new GameeServiceImpl(vertx);
    }

    @Override
    public void register(Message<JsonArray> msg) {
        log.debug("Registering Gamee profiles with data: {}", msg.body());
        service.register(JsonUtil.fromJsonArray(msg.body(), GameeProfile.class));
        success(msg);
    }

    @Override
    public void claim(Message<String> msg) {
        log.debug("Claiming Gamee profile with phone: {}", msg.body());
        service.claim(msg.body());
        success(msg);
    }
}
