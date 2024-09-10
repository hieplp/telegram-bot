package dev.hieplp.telegram.bot.toma.handle;

import io.vertx.core.eventbus.Message;

public interface TomaHandler {
    void handleRegister(Message<String> msg);

    void handleClaimFarming(Message<String> msg);

    void handleClaimCheckin(Message<String> msg);

    void handlePlay(Message<String> msg);
}
