package dev.hieplp.telegram.bot.nomis.handler.impl;

import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.nomis.config.Profile;
import dev.hieplp.telegram.bot.nomis.handler.NomisHandler;
import dev.hieplp.telegram.bot.nomis.service.NomisService;
import dev.hieplp.telegram.bot.nomis.service.impl.NomisServiceImpl;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class NomisHandlerImpl extends BaseHandler implements NomisHandler {

    private final NomisService service;

    public NomisHandlerImpl(Vertx vertx) {
        super(vertx);
        this.service = new NomisServiceImpl(vertx);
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
}
