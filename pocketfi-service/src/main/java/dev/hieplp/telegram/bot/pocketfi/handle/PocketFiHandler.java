package dev.hieplp.telegram.bot.pocketfi.handle;

import io.vertx.core.eventbus.Message;

public interface PocketFiHandler {
    void handleRegister(Message<String> msg);

    void handleClaim(Message<String> msg);
}
