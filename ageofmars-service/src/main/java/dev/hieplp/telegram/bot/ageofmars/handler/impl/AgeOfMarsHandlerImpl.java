package dev.hieplp.telegram.bot.ageofmars.handler.impl;

import dev.hieplp.telegram.bot.ageofmars.config.Profile;
import dev.hieplp.telegram.bot.ageofmars.handler.AgeOfMarsHandler;
import dev.hieplp.telegram.bot.ageofmars.service.AgeOfMarsService;
import dev.hieplp.telegram.bot.ageofmars.service.impl.AgeOfMarsServiceImpl;
import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class AgeOfMarsHandlerImpl extends BaseHandler implements AgeOfMarsHandler {

    private final AgeOfMarsService service;

    public AgeOfMarsHandlerImpl(Vertx vertx) {
        super(vertx);
        this.service = new AgeOfMarsServiceImpl(vertx);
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
    public void handleClaimCheckin(Message<String> msg) {
        log.info("Handle profile claim checkin: {}", msg.body());
        this.service.claimCheckin(msg.body());
        success(msg);
    }

    @Override
    public void handleClaimTasks(Message<String> msg) {
        log.info("Handle profile claim tasks: {}", msg.body());
        this.service.claimTasks(msg.body());
        success(msg);
    }

    @Override
    public void handleUpgrade(Message<String> msg) {
        log.info("Handle profile upgrade: {}", msg.body());
        this.service.upgrade(msg.body());
        success(msg);
    }
}
