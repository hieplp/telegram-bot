package dev.hieplp.telegram.bot.tothemoon.handler.impl;

import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.tothemoon.config.Profile;
import dev.hieplp.telegram.bot.tothemoon.handler.ToTheMoonHandler;
import dev.hieplp.telegram.bot.tothemoon.service.ToTheMoonService;
import dev.hieplp.telegram.bot.tothemoon.service.impl.ToTheMoonServiceImpl;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class ToTheMoonHandlerImpl extends BaseHandler implements ToTheMoonHandler {

    private final ToTheMoonService service;

    public ToTheMoonHandlerImpl(Vertx vertx) {
        super(vertx);
        this.service = new ToTheMoonServiceImpl(vertx);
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
        this.service.claimFarm(msg.body());
        success(msg);
    }

    @Override
    public void handleClaimCheckin(Message<String> msg) {
        log.info("Handle profile claim checkin: {}", msg.body());
        this.service.checkin(msg.body());
        success(msg);
    }

    @Override
    public void handleClaimPlanet(Message<String> msg) {
        log.info("Handle profile claim planet: {}", msg.body());
        this.service.explore(msg.body());
        success(msg);
    }

    @Override
    public void handleClaimTasks(Message<String> msg) {
        log.info("Handle profile claim tasks: {}", msg.body());
        this.service.claimTasks(msg.body());
        success(msg);
    }
}
