package dev.hieplp.telegram.bot.handler.impl;

import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.common.model.ArixProfile;
import dev.hieplp.telegram.bot.common.util.JsonUtil;
import dev.hieplp.telegram.bot.handler.ArixHandler;
import dev.hieplp.telegram.bot.service.ArixService;
import dev.hieplp.telegram.bot.service.impl.ArixServiceImpl;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import io.vertx.core.json.JsonArray;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ArixHandlerImpl extends BaseHandler implements ArixHandler {

    private final ArixService service;

    public ArixHandlerImpl(Vertx vertx) {
        super(vertx);
        this.service = new ArixServiceImpl(vertx);
    }

    @Override
    public void register(Message<JsonArray> msg) {
        log.debug("Registering: {}", msg.body());
        final var profiles = JsonUtil.fromJsonArray(msg.body(), ArixProfile.class);
        service.register(profiles);
        success(msg);
    }

    @Override
    public void claim(Message<String> msg) {
        log.debug("Claiming Arix token for phone: {}", msg.body());
        service.claim(msg.body());
        success(msg);
    }
}
