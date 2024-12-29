package dev.hieplp.telegram.bot.etherdrop.handler;

import io.vertx.core.eventbus.Message;

public interface ProfileHandler {
    void register(Message<String> msg);
}
