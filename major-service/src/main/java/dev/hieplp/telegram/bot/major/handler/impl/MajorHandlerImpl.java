package dev.hieplp.telegram.bot.major.handler.impl;

import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.major.handler.MajorHandler;
import dev.hieplp.telegram.bot.major.service.MajorService;
import dev.hieplp.telegram.bot.major.service.impl.MajorServiceImpl;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class MajorHandlerImpl extends BaseHandler implements MajorHandler {

    private final MajorService service;

    public MajorHandlerImpl(Vertx vertx) {
        super(vertx);
        this.service = new MajorServiceImpl(vertx);
    }

    @Override
    public void handleRegister(Message<String> msg) {
        log.info("Handle profile register: {}", msg.body());
        this.service.register(msg.body());
        success(msg);
    }

    @Override
    public void handleClaimCheckin(Message<String> msg) {
        log.info("Handle profile claim checkin: {}", msg.body());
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
    public void handleHoldCoin(Message<String> msg) {
        log.info("Handle profile hold coin: {}", msg.body());
        this.service.holdCoin(msg.body());
        success(msg);
    }

    @Override
    public void handleSpinRoulette(Message<String> msg) {
        log.info("Handle profile spin roulette: {}", msg.body());
        this.service.spinRoulette(msg.body());
        success(msg);
    }

    @Override
    public void handleSwipeCoin(Message<String> msg) {
        log.info("Handle profile swipe coin: {}", msg.body());
        this.service.swipeCoin(msg.body());
        success(msg);
    }

    @Override
    public void handlePuzzleDurov(Message<String> msg) {
        log.info("Handle profile puzzle durov: {}", msg.body());
        this.service.puzzleDurov(msg.body());
        success(msg);
    }
}
