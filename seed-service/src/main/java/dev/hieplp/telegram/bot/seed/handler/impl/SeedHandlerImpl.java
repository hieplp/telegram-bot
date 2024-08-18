package dev.hieplp.telegram.bot.seed.handler.impl;

import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.seed.config.Profile;
import dev.hieplp.telegram.bot.seed.handler.SeedHandler;
import dev.hieplp.telegram.bot.seed.service.SeedService;
import dev.hieplp.telegram.bot.seed.service.impl.SeedServiceImpl;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class SeedHandlerImpl extends BaseHandler implements SeedHandler {

    private final SeedService service;

    public SeedHandlerImpl(Vertx vertx) {
        super(vertx);
        this.service = new SeedServiceImpl(vertx);
    }

    @Override
    public void handleRegister(Message<List<Profile>> msg) {
        log.info("Handle profile register: {}", msg.body());
        this.service.register(msg.body());
        success(msg);
    }

    @Override
    public void handleClaimFarm(Message<String> msg) {
        log.info("Handle profile claim farm: {}", msg.body());
        this.service.claim(msg.body());
        success(msg);
    }

    @Override
    public void handleClaimCheckin(Message<String> msg) {
        log.info("Handle profile claim checkin: {}", msg.body());
        this.service.checkin(msg.body());
        success(msg);
    }

}
