package dev.hieplp.telegram.bot.midas.handler.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.common.constants.StatusCode;
import dev.hieplp.telegram.bot.midas.handler.GameHandler;
import dev.hieplp.telegram.bot.midas.service.GameService;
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
        this.service.checkin(msg.body());
        msg.reply(StatusCode.SUCCESS);
    }

    @Override
    public void playGames(Message<String> msg) {
        log.info("Handle playGames: {}", msg.body());
        this.service.playGames(msg.body());
        msg.reply(StatusCode.SUCCESS);
    }

    @Override
    public void claimTasks(Message<String> msg) {
        log.info("Handle claimTasks: {}", msg.body());
        this.service.claimTasks(msg.body());
        msg.reply(StatusCode.SUCCESS);
    }
}
