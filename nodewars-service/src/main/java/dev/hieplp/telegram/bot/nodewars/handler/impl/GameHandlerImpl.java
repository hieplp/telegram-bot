package dev.hieplp.telegram.bot.nodewars.handler.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.common.constants.StatusCode;
import dev.hieplp.telegram.bot.nodewars.handler.GameHandler;
import dev.hieplp.telegram.bot.nodewars.service.GameService;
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
    public void checkin(Message<String> msg) {
        log.info("Handle checkin: {}", msg.body());
        service.checkin(msg.body());
        msg.reply(StatusCode.SUCCESS);
    }

    @Override
    public void claim(Message<String> msg) {
        log.info("Handle claim: {}", msg.body());
        service.claim(msg.body());
        msg.reply(StatusCode.SUCCESS);
    }

    @Override
    public void claimTasks(Message<String> msg) {
        log.info("Handle claimTasks: {}", msg.body());
        service.claimTasks(msg.body());
        msg.reply(StatusCode.SUCCESS);
    }

    @Override
    public void claimGames(Message<String> msg) {
        log.info("Handle claimGames: {}", msg.body());
        service.claimGames(msg.body());
        msg.reply(StatusCode.SUCCESS);
    }
}
