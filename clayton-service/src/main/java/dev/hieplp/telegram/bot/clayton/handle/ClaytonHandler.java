package dev.hieplp.telegram.bot.clayton.handle;

import io.vertx.core.eventbus.Message;

public interface ClaytonHandler {
    void handleRegister(Message<String> msg);

    void handleClaim(Message<String> msg);

    void handleCheckin(Message<String> msg);

    void handlePlayGame512(Message<String> msg);
}
