package dev.hieplp.telegram.bot.common.handler;

import io.vertx.core.eventbus.Message;
import io.vertx.core.json.JsonArray;

public interface ProxyHandler {
    void handleRegister(Message<JsonArray> msg);
}
