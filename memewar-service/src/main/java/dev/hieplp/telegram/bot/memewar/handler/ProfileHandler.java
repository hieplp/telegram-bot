package dev.hieplp.telegram.bot.memewar.handler;

import io.vertx.core.eventbus.Message;

public interface ProfileHandler {
    void register(Message<String> msg);
}
