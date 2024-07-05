package dev.hieplp.telegram.bot.pixel.handle.impl;

import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.pixel.config.Profile;
import dev.hieplp.telegram.bot.pixel.handle.PixelHandler;
import dev.hieplp.telegram.bot.pixel.service.PixelService;
import dev.hieplp.telegram.bot.pixel.service.impl.PixelServiceImpl;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class PixelHandlerImpl extends BaseHandler implements PixelHandler {

    private final PixelService service;

    public PixelHandlerImpl(Vertx vertx) {
        super(vertx);
        service = new PixelServiceImpl(vertx);
    }

    @Override
    public void handleRegister(Message<List<Profile>> msg) {
        log.info("Handle profile register");
        log.debug("Handle profile register: {}", msg.body());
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
    public void handleCheckin(Message<String> msg) {
        log.info("Handle profile checkin: {}", msg.body());
        service.checkin(msg.body());
        success(msg);
    }

    @Override
    public void handleDailyCombo(Message<String> msg) {
        log.info("Handle profile daily combo: {}", msg.body());
        service.dailyCombo(msg.body());
        success(msg);
    }

    @Override
    public void handleBuyPets(Message<String> msg) {
        log.info("Handle profile buy pets: {}", msg.body());
        service.buyPets(msg.body());
        success(msg);
    }
}
