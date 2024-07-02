package dev.hieplp.telegram.bot.bump.handle.impl;

import dev.hieplp.telegram.bot.bump.config.Profile;
import dev.hieplp.telegram.bot.bump.handle.BumpHandler;
import dev.hieplp.telegram.bot.bump.service.BumpService;
import dev.hieplp.telegram.bot.bump.service.impl.BumpServiceImpl;
import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.common.util.JsonUtil;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import io.vertx.core.json.JsonArray;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class BumpHandlerImpl extends BaseHandler implements BumpHandler {

    private final BumpService service;

    public BumpHandlerImpl(Vertx vertx) {
        super(vertx);
        this.service = new BumpServiceImpl(vertx);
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
