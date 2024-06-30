package dev.hieplp.telegram.bot.handler.impl;

import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.common.model.CexpProfile;
import dev.hieplp.telegram.bot.common.util.JsonUtil;
import dev.hieplp.telegram.bot.handler.CexpHandler;
import dev.hieplp.telegram.bot.service.CexpService;
import dev.hieplp.telegram.bot.service.impl.CexpServiceImpl;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import io.vertx.core.json.JsonArray;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CexpHandlerImpl extends BaseHandler implements CexpHandler {

    private final CexpService service;

    public CexpHandlerImpl(Vertx vertx) {
        super(vertx);
        service = new CexpServiceImpl(vertx);
    }

    @Override
    public void register(Message<JsonArray> msg) {
        log.debug("Registering CEXP with data: {}", msg.body());
        var profiles = JsonUtil.fromJsonArray(msg.body(), CexpProfile.class);
        service.register(profiles);
        success(msg);
    }

    @Override
    public void claim(Message<String> msg) {
        log.debug("Claiming CEXP reward for phone: {}", msg.body());
        service.claim(msg.body());
        success(msg);
    }
}
