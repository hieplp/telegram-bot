package dev.hieplp.telegram.bot.handler;

import io.vertx.core.eventbus.Message;
import io.vertx.core.json.JsonArray;

public interface BlumHandler {
    void register(Message<JsonArray> msg);

    void claim(Message<String> msg);

    void play(Message<String> msg);
}
