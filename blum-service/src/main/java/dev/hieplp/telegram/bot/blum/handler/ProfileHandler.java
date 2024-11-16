package dev.hieplp.telegram.bot.blum.handler;

import io.vertx.core.eventbus.Message;

public interface ProfileHandler {
    void register(Message<String> msg);
}
