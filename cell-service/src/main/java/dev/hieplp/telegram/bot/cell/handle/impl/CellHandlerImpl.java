package dev.hieplp.telegram.bot.cell.handle.impl;

import dev.hieplp.telegram.bot.cell.config.Profile;
import dev.hieplp.telegram.bot.cell.handle.CellHandler;
import dev.hieplp.telegram.bot.cell.service.CellService;
import dev.hieplp.telegram.bot.cell.service.impl.CellServiceImpl;
import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class CellHandlerImpl extends BaseHandler implements CellHandler {

    private final CellService service;

    public CellHandlerImpl(Vertx vertx) {
        super(vertx);
        service = new CellServiceImpl(vertx);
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
        log.info("Handle profile claim");
        log.debug("Handle profile claim: {}", msg.body());
        service.claim(msg.body());
        success(msg);
    }
}
