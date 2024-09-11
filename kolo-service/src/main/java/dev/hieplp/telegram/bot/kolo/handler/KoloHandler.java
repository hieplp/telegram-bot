package dev.hieplp.telegram.bot.kolo.handler;

import io.vertx.core.eventbus.Message;

public interface KoloHandler {
    void handleRegister(Message<String> msg);

    void handleClaim(Message<String> msg);

    void handleCheckin(Message<String> msg);
}
