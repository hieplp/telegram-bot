package dev.hieplp.telegram.bot.leapapp.handler.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.common.constants.StatusCode;
import dev.hieplp.telegram.bot.leapapp.handler.GameHandler;
import dev.hieplp.telegram.bot.leapapp.service.GameService;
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
    public void checkIn(Message<String> msg) {
        log.info("Handle checkIn: {}", msg.body());
        service.checkIn(msg.body());
        msg.reply(StatusCode.SUCCESS);
    }

    @Override
    public void claimHourlyReward(Message<String> msg) {
        log.info("Handle claimHourlyReward: {}", msg.body());
        service.claimHourlyReward(msg.body());
        msg.reply(StatusCode.SUCCESS);
    }

    @Override
    public void playGames(Message<String> msg) {
        log.info("Handle playGames: {}", msg.body());
        service.playGames(msg.body());
        msg.reply(StatusCode.SUCCESS);
    }

    @Override
    public void tasks(Message<String> msg) {
        log.info("Handle tasks: {}", msg.body());
        service.tasks(msg.body());
        msg.reply(StatusCode.SUCCESS);
    }
}
