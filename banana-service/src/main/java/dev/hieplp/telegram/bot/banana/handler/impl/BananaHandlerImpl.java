package dev.hieplp.telegram.bot.banana.handler.impl;

import dev.hieplp.telegram.bot.banana.config.Profile;
import dev.hieplp.telegram.bot.banana.handler.BananaHandler;
import dev.hieplp.telegram.bot.banana.service.BananaService;
import dev.hieplp.telegram.bot.banana.service.impl.BananaServiceImpl;
import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class BananaHandlerImpl extends BaseHandler implements BananaHandler {

    private final BananaService service;

    public BananaHandlerImpl(Vertx vertx) {
        super(vertx);
        this.service = new BananaServiceImpl(vertx);
    }

    @Override
    public void handleRegister(Message<List<Profile>> msg) {
        log.info("Handle profile register: {}", msg.body());
        this.service.register(msg.body());
        success(msg);
    }

    @Override
    public void handleClaimClicks(Message<String> msg) {
        log.info("Handle profile claim clicks: {}", msg.body());
        this.service.claimClicks(msg.body());
        success(msg);
    }

    @Override
    public void handleClaimLottery(Message<String> msg) {
        log.info("Handle profile claim lottery: {}", msg.body());
        this.service.claimLottery(msg.body());
        success(msg);
    }

    @Override
    public void handleSwapBanana(Message<String> msg) {
        log.info("Handle profile swap banana: {}", msg.body());
        this.service.swapBanana(msg.body());
        success(msg);
    }

}
