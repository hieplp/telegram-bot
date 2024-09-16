package dev.hieplp.telegram.bot.cryptorank.handle;

import io.vertx.core.eventbus.Message;

public interface CryptoRankHandler {
    void handleRegister(Message<String> msg);

    void handleClaim(Message<String> msg);

    void handleClaimTasks(Message<String> msg);
}
