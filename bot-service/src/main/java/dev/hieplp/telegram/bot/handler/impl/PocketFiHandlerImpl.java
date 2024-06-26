package dev.hieplp.telegram.bot.handler.impl;

import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.common.model.PocketFiProfile;
import dev.hieplp.telegram.bot.handler.PocketFiHandler;
import dev.hieplp.telegram.bot.service.PocketFiService;
import dev.hieplp.telegram.bot.service.impl.PocketFiServiceImpl;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class PocketFiHandlerImpl extends BaseHandler implements PocketFiHandler {

    private final PocketFiService service;

    public PocketFiHandlerImpl(Vertx vertx) {
        super(vertx);
        this.service = new PocketFiServiceImpl(vertx);
    }

    @Override
    public void register(Message<JsonArray> msg) {
        log.info("Registering: {}", msg.body());
        var profiles = msg.body().stream()
                .map(obj -> ((JsonObject) obj).mapTo(PocketFiProfile.class))
                .toList();
        service.register(profiles);
        msg.reply("OK");
    }

    @Override
    public void claim(Message<String> msg) {
        log.info("Claiming: {}", msg.body());
        service.claim(msg.body());
        msg.reply("OK");
    }
}
