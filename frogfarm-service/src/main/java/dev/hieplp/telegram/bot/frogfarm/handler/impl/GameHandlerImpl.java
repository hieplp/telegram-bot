package dev.hieplp.telegram.bot.frogfarm.handler.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.common.constants.StatusCode;
import dev.hieplp.telegram.bot.frogfarm.handler.GameHandler;
import dev.hieplp.telegram.bot.frogfarm.service.GameService;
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
    public void claimReward(Message<String> msg) {
        log.info("Handle claimReward: {}", msg.body());
        service.claimReward(msg.body());
        msg.reply(StatusCode.SUCCESS);
    }

    @Override
    public void tasks(Message<String> msg) {
        log.info("Handle tasks: {}", msg.body());
        service.tasks(msg.body());
        msg.reply(StatusCode.SUCCESS);
    }
}
