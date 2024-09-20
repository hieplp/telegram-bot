package dev.hieplp.telegram.bot.seed.handle;

import io.vertx.core.eventbus.Message;

public interface SeedHandler {
    void handleRegister(Message<String> msg);

    void handleClaim(Message<String> msg);

    void handleCheckin(Message<String> msg);

    void handleClaimTasks(Message<String> msg);
}
