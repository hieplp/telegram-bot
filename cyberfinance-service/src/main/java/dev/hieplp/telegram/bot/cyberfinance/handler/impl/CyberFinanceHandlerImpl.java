package dev.hieplp.telegram.bot.cyberfinance.handler.impl;

import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.cyberfinance.config.Profile;
import dev.hieplp.telegram.bot.cyberfinance.handler.CyberFinanceHandler;
import dev.hieplp.telegram.bot.cyberfinance.service.CyberFinanceService;
import dev.hieplp.telegram.bot.cyberfinance.service.impl.CyberFinanceServiceImpl;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class CyberFinanceHandlerImpl extends BaseHandler implements CyberFinanceHandler {

    private final CyberFinanceService service;

    public CyberFinanceHandlerImpl(Vertx vertx) {
        super(vertx);
        this.service = new CyberFinanceServiceImpl(vertx);
    }

    @Override
    public void handleRegister(Message<List<Profile>> msg) {
        log.info("Handle profile register: {}", msg.body());
        this.service.register(msg.body());
        success(msg);
    }

    @Override
    public void handleClaimMining(Message<String> msg) {
        log.info("Handle profile claim checkin: {}", msg.body());
        this.service.claim(msg.body());
        success(msg);
    }

    @Override
    public void handleClaimTasks(Message<String> msg) {
        log.info("Handle profile claim tasks: {}", msg.body());
        this.service.claimTasks(msg.body());
        success(msg);
    }

    @Override
    public void handleWatchAds(Message<String> msg) {
        log.info("Handle profile watch ads: {}", msg.body());
        this.service.claimAds(msg.body());
        success(msg);
    }

    @Override
    public void handleBoost(Message<String> msg) {
        log.info("Handle profile boost: {}", msg.body());
        this.service.boost(msg.body());
        success(msg);
    }
}
