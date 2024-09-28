package dev.hieplp.telegram.bot.bits.handle;

import io.vertx.core.eventbus.Message;

public interface BitsHandler {

    void handleRegister(Message<String> msg);

    void handleTrade(Message<String> msg);

    void handleCheckIn(Message<String> msg);

    void handleClaimTasks(Message<String> msg);
}
