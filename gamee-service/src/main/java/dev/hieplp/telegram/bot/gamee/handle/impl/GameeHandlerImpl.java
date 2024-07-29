package dev.hieplp.telegram.bot.gamee.handle.impl;

import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.gamee.config.Profile;
import dev.hieplp.telegram.bot.gamee.handle.GameeHandler;
import dev.hieplp.telegram.bot.gamee.service.GameeService;
import dev.hieplp.telegram.bot.gamee.service.impl.GameeServiceImpl;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class GameeHandlerImpl extends BaseHandler implements GameeHandler {

    private final GameeService service;

    public GameeHandlerImpl(Vertx vertx) {
        super(vertx);
        service = new GameeServiceImpl(vertx);
    }

    @Override
    public void handleRegister(Message<List<Profile>> msg) {
        log.info("Handle profile register");
        log.debug("Handle profile register: {}", msg.body());
        service.register(msg.body());
        success(msg);
    }

    @Override
    public void handleClaim(Message<String> msg) {
        log.info("Handle profile claim");
        log.debug("Handle profile claim: {}", msg.body());
        service.claim(msg.body());
        success(msg);
    }

    @Override
    public void handleClaimActivities(Message<String> msg) {
        log.info("Handle profile claim activities");
        log.debug("Handle profile claim activities: {}", msg.body());
        service.claimActivities(msg.body());
        success(msg);
    }

}
