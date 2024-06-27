package dev.hieplp.telegram.bot.handler.impl;

import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.common.model.TimeFarmProfile;
import dev.hieplp.telegram.bot.common.util.JsonUtil;
import dev.hieplp.telegram.bot.handler.TimeFarmHandler;
import dev.hieplp.telegram.bot.service.TimeFarmService;
import dev.hieplp.telegram.bot.service.impl.TimeFarmServiceImpl;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import io.vertx.core.json.JsonArray;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class TimeFarmHandlerImpl extends BaseHandler implements TimeFarmHandler {

    private final TimeFarmService service;

    public TimeFarmHandlerImpl(Vertx vertx) {
        super(vertx);
        this.service = new TimeFarmServiceImpl(vertx);
    }

    @Override
    public void register(Message<JsonArray> msg) {
        log.debug("Registering Time Farm with data: {}", msg.body());
        service.register(JsonUtil.fromJsonArray(msg.body(), TimeFarmProfile.class));
        success(msg);
    }

    @Override
    public void claim(Message<String> msg) {
        log.debug("Claiming Time Farm with data: {}", msg.body());
        service.claim(msg.body());
        success(msg);
    }
}
