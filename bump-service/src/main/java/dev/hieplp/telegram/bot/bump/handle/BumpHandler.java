package dev.hieplp.telegram.bot.bump.handle;

import io.vertx.core.eventbus.Message;
import io.vertx.core.json.JsonArray;

public interface BumpHandler {
    void handleRegister(Message<JsonArray> msg);

    void handleClaim(Message<String> msg);
}
