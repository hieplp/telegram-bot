package dev.hieplp.telegram.bot.gamee.handle;

import io.vertx.core.eventbus.Message;
import io.vertx.core.json.JsonArray;

public interface GameeHandler {
    void handleRegister(Message<JsonArray> msg);

    void handleClaim(Message<String> msg);
}
