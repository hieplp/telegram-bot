package dev.hieplp.telegram.bot.yescoin.handler;

import io.vertx.core.eventbus.Message;

public interface GameHandler {

    void claimOffline(Message<String> msg);

    void claimCoins(Message<String> msg);
}
