package dev.hieplp.telegram.bot.cryptorank.handler;

import io.vertx.core.eventbus.Message;

public interface GameHandler {
    void claim(Message<String> msg);

    void claimTasks(Message<String> msg);
}
