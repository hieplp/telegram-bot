package dev.hieplp.telegram.bot.mq.handle;

import io.vertx.core.eventbus.Message;

public interface MqHandler {
    void handleRegister(Message<String> msg);

    void handleClaim(Message<String> msg);

    void handleClaimGames(Message<String> msg);
}
