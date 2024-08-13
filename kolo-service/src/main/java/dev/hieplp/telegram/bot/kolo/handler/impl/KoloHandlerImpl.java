package dev.hieplp.telegram.bot.kolo.handler.impl;

import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.kolo.config.Profile;
import dev.hieplp.telegram.bot.kolo.handler.KoloHandler;
import dev.hieplp.telegram.bot.kolo.service.KoloService;
import dev.hieplp.telegram.bot.kolo.service.impl.KoloServiceImpl;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class KoloHandlerImpl extends BaseHandler implements KoloHandler {

    private final KoloService service;

    public KoloHandlerImpl(Vertx vertx) {
        super(vertx);
        this.service = new KoloServiceImpl(vertx);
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
}
