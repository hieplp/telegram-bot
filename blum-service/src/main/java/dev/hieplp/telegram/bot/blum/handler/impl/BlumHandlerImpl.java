package dev.hieplp.telegram.bot.blum.handler.impl;

import dev.hieplp.telegram.bot.blum.config.Profile;
import dev.hieplp.telegram.bot.blum.handler.BlumHandler;
import dev.hieplp.telegram.bot.blum.service.BlumService;
import dev.hieplp.telegram.bot.blum.service.impl.BlumServiceImpl;
import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class BlumHandlerImpl extends BaseHandler implements BlumHandler {

    private final BlumService service;

    public BlumHandlerImpl(Vertx vertx) {
        super(vertx);
        this.service = new BlumServiceImpl(vertx);
        log.info("Init BlumHandlerImpl");
    }

    @Override
    public void handleRegister(Message<List<Profile>> msg) {
        log.info("Handle profile register: {}", msg.body());
        this.service.register(msg.body());
        success(msg);
    }

    @Override
    public void handleClaim(Message<String> msg) {
        log.info("Handle profile claim: {}", msg.body());
        this.service.claim(msg.body());
        success(msg);
    }

    @Override
    public void handleCheckin(Message<String> msg) {
        log.info("Handle profile checkin: {}", msg.body());
        this.service.checkin(msg.body());
        success(msg);
    }

    @Override
    public void handleClaimTasks(Message<String> msg) {
        log.info("Handle profile claim tasks: {}", msg.body());
        this.service.claimTasks(msg.body());
        success(msg);
    }

    @Override
    public void handlePlayAllGames(Message<String> msg) {
        log.info("Handle profile play all games: {}", msg.body());
        this.service.playAllGames(msg.body());
        success(msg);
    }
}
