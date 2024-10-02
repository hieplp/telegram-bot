package dev.hieplp.telegram.bot.freedogs.handle;

import io.vertx.core.eventbus.Message;

public interface FreeDogsHandler {

    void handleRegister(Message<String> msg);

    void handleClaim(Message<String> msg);

    void handleClaimTasks(Message<String> msg);
}
