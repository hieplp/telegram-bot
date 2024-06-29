package dev.hieplp.telegram.bot.handler;

import io.vertx.core.eventbus.Message;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

public interface BlumHandler {
    void register(Message<JsonArray> msg);

    void claim(Message<String> msg);

    void solveTask(Message<JsonObject> msg);

    void play(Message<JsonObject> msg);
}
