package dev.hieplp.telegram.bot.arena.handler;

import io.vertx.core.eventbus.Message;
import io.vertx.core.json.JsonArray;

public interface ArenaHandler {
    void handleRegister(Message<JsonArray> msg);

    void handleClaim(Message<String> msg);
}
