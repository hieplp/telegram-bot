package dev.hieplp.telegram.bot.etherdrop.handle;

import io.vertx.core.eventbus.Message;

public interface EtherDropHandler {

    void handleRegister(Message<String> msg);

    void handleClaimTasks(Message<String> msg);

    void handleCheckIn(Message<String> msg);
}
