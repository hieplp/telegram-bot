package dev.hieplp.telegram.bot.agent301.handle;

import io.vertx.core.eventbus.Message;

public interface Agent301Handler {
    void handleRegister(Message<String> msg);

    void handleClaim(Message<String> msg);

    void handleClaimTasks(Message<String> msg);
}
