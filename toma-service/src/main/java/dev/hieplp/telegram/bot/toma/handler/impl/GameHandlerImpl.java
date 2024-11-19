package dev.hieplp.telegram.bot.toma.handler.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.common.constants.StatusCode;
import dev.hieplp.telegram.bot.toma.handler.GameHandler;
import dev.hieplp.telegram.bot.toma.service.GameService;
import io.vertx.core.eventbus.Message;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor(onConstructor = @__({@Inject}))
public class GameHandlerImpl implements GameHandler {

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Private fields
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private final GameService service;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Methods
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void claim(Message<String> msg) {
        log.info("Handle claim: {}", msg.body());
        service.claim(msg.body());
        msg.reply(StatusCode.SUCCESS);
    }

    @Override
    public void claimCheckin(Message<String> msg) {
        log.info("Handle claimCheckin: {}", msg.body());
        service.claimCheckin(msg.body());
        msg.reply(StatusCode.SUCCESS);
    }

    @Override
    public void claimGames(Message<String> msg) {
        log.info("Handle claimGames: {}", msg.body());
        service.claimGames(msg.body());
        msg.reply(StatusCode.SUCCESS);
    }
}
