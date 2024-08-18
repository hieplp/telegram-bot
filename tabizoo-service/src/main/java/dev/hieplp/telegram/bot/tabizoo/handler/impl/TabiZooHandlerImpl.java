package dev.hieplp.telegram.bot.tabizoo.handler.impl;

import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.tabizoo.config.Profile;
import dev.hieplp.telegram.bot.tabizoo.handler.TabiZooHandler;
import dev.hieplp.telegram.bot.tabizoo.service.TabiZooService;
import dev.hieplp.telegram.bot.tabizoo.service.impl.TabiZooServiceImpl;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class TabiZooHandlerImpl extends BaseHandler implements TabiZooHandler {

    private final TabiZooService service;

    public TabiZooHandlerImpl(Vertx vertx) {
        super(vertx);
        this.service = new TabiZooServiceImpl(vertx);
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
    public void handleUpgradeFarm(Message<String> msg) {
        log.info("Handle profile upgrade farm: {}", msg.body());
        this.service.upgradeFarm(msg.body());
        success(msg);
    }

    @Override
    public void handleClaimTasks(Message<String> msg) {
        log.info("Handle profile claim tasks: {}", msg.body());
        this.service.claimTasks(msg.body());
        success(msg);
    }
}
