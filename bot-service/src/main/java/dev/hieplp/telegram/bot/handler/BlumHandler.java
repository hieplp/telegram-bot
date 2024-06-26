package dev.hieplp.telegram.bot.handler;

import io.vertx.core.eventbus.Message;
import io.vertx.core.json.JsonObject;

public interface BlumHandler {
    void solveTask(Message<JsonObject> msg);

    void claim(Message<JsonObject> msg);

    void play(Message<JsonObject> msg);
}
