package dev.hieplp.telegram.bot.tonstation.handle;

import io.vertx.core.eventbus.Message;

public interface TonStationHandler {

    void handleRegister(Message<String> msg);

    void handleFarm(Message<String> msg);

    void handleClaimTasks(Message<String> msg);
}
