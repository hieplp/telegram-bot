package dev.hieplp.telegram.bot.etherdrop.handler.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.common.constants.StatusCode;
import dev.hieplp.telegram.bot.etherdrop.handler.GameHandler;
import dev.hieplp.telegram.bot.etherdrop.service.GameService;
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
    public void claimDailyBonus(Message<String> msg) {
        log.info("Handle claimDailyBonus: {}", msg.body());
        this.service.claimDailyBonus(msg.body());
        msg.reply(StatusCode.SUCCESS);
    }

    @Override
    public void claimWelcomeBonus(Message<String> msg) {
        log.info("Handle claimWelcomeBonus: {}", msg.body());
        this.service.claimWelcomeBonus(msg.body());
        msg.reply(StatusCode.SUCCESS);
    }

    @Override
    public void claimTasks(Message<String> msg) {
        log.info("Handle claimTasks: {}", msg.body());
        this.service.claimTasks(msg.body());
        msg.reply(StatusCode.SUCCESS);
    }

    @Override
    public void placeOrders(Message<String> msg) {
        log.info("Handle placeOrders: {}", msg.body());
        this.service.placeOrders(msg.body());
        msg.reply(StatusCode.SUCCESS);
    }
}
