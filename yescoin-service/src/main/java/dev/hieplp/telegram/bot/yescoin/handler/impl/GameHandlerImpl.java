package dev.hieplp.telegram.bot.yescoin.handler.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.common.constants.StatusCode;
import dev.hieplp.telegram.bot.yescoin.handler.GameHandler;
import dev.hieplp.telegram.bot.yescoin.service.GameService;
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
    public void claimOffline(Message<String> msg) {
        log.info("Handle claimOffline: {}", msg.body());
        this.service.claimOffline(msg.body());
        msg.reply(StatusCode.SUCCESS);
    }

    @Override
    public void claimCoins(Message<String> msg) {
        log.info("Handle claimCoins: {}", msg.body());
        this.service.claimCoins(msg.body());
        msg.reply(StatusCode.SUCCESS);
    }
}
