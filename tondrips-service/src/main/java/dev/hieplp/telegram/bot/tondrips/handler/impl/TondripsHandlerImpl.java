package dev.hieplp.telegram.bot.tondrips.handler.impl;

import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.tondrips.config.Profile;
import dev.hieplp.telegram.bot.tondrips.handler.TondripsHandler;
import dev.hieplp.telegram.bot.tondrips.service.TondripsService;
import dev.hieplp.telegram.bot.tondrips.service.impl.TondripsServiceImpl;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class TondripsHandlerImpl extends BaseHandler implements TondripsHandler {

    private final TondripsService service;

    public TondripsHandlerImpl(Vertx vertx) {
        super(vertx);
        this.service = new TondripsServiceImpl(vertx);
    }

    @Override
    public void handleRegister(Message<List<Profile>> msg) {
        log.info("Handle profile register: {}", msg.body());
        this.service.register(msg.body());
        success(msg);
    }

    @Override
    public void handleClaimMining(Message<String> msg) {
        log.info("Handle profile claim mining: {}", msg.body());
        this.service.claim(msg.body());
        success(msg);
    }

    @Override
    public void handleClaimTasks(Message<String> msg) {
        log.info("Handle profile claim tasks: {}", msg.body());
        this.service.claimTasks(msg.body());
        success(msg);
    }
}
