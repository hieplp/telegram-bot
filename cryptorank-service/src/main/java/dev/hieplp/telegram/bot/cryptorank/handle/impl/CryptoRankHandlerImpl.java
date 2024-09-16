package dev.hieplp.telegram.bot.cryptorank.handle.impl;

import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.cryptorank.handle.CryptoRankHandler;
import dev.hieplp.telegram.bot.cryptorank.service.CryptoRankService;
import dev.hieplp.telegram.bot.cryptorank.service.impl.CryptoRankServiceImpl;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CryptoRankHandlerImpl extends BaseHandler implements CryptoRankHandler {

    private final CryptoRankService service;

    public CryptoRankHandlerImpl(Vertx vertx) {
        super(vertx);
        service = new CryptoRankServiceImpl(vertx);
    }

    @Override
    public void handleRegister(Message<String> msg) {
        log.info("Handle profile register: {}", msg.body());
        service.register(msg.body());
        success(msg);
    }

    @Override
    public void handleClaim(Message<String> msg) {
        log.info("Handle profile claim: {}", msg.body());
        service.claim(msg.body());
        success(msg);
    }

    @Override
    public void handleClaimTasks(Message<String> msg) {
        log.info("Handle profile claim tasks: {}", msg.body());
        service.claimTasks(msg.body());
        success(msg);
    }
}
