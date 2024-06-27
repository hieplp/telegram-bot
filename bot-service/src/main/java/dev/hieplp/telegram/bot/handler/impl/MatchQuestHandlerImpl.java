package dev.hieplp.telegram.bot.handler.impl;

import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.common.model.MatchQuestProfile;
import dev.hieplp.telegram.bot.common.util.JsonUtil;
import dev.hieplp.telegram.bot.handler.MatchQuestHandler;
import dev.hieplp.telegram.bot.service.MatchQuestService;
import dev.hieplp.telegram.bot.service.impl.MatchQuestServiceImpl;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import io.vertx.core.json.JsonArray;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class MatchQuestHandlerImpl extends BaseHandler implements MatchQuestHandler {

    private final MatchQuestService service;

    public MatchQuestHandlerImpl(Vertx vertx) {
        super(vertx);
        this.service = new MatchQuestServiceImpl(vertx);
    }

    @Override
    public void register(Message<JsonArray> msg) {
        log.debug("Registering: {}", msg.body());
        final var profiles = JsonUtil.fromJsonArray(msg.body(), MatchQuestProfile.class);
        service.register(profiles);
        success(msg);
    }

    @Override
    public void claim(Message<String> msg) {
        log.debug("Claiming MatchQuest token for phone: {}", msg.body());
        service.claim(msg.body());
        success(msg);
    }
}
