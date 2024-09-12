package dev.hieplp.telegram.bot.timefarm.handle;

import io.vertx.core.eventbus.Message;

public interface TimeFarmHandler {
    void handleRegister(Message<String> msg);

    void handleClaim(Message<String> msg);

    void handleCheckin(Message<String> msg);

    void handleUpgradeLevel(Message<String> msg);

    void handleClaimTasks(Message<String> msg);
}
