package dev.hieplp.telegram.bot.ueex.handle;

import io.vertx.core.eventbus.Message;

public interface UeexHandler {
    void handleRegister(Message<String> msg);

    void handleClaim(Message<String> msg);
}
