package dev.hieplp.telegram.bot.blum.handler;

import io.vertx.core.eventbus.Message;

public interface BlumHandler {
    void handleRegister(Message<String> msg);

    void handleClaim(Message<String> msg);

    void handleCheckin(Message<String> msg);

    void handleClaimTasks(Message<String> msg);

    void handlePlayAllGames(Message<String> msg);
}
