package dev.hieplp.telegram.bot.cryptorank.handler;

import io.vertx.core.eventbus.Message;

public interface ProfileHandler {
    void register(Message<String> msg);
}
