package dev.hieplp.telegram.bot.cell.handle;

import io.vertx.core.eventbus.Message;
import io.vertx.core.json.JsonArray;

public interface CellHandler {
    void handleRegister(Message<JsonArray> msg);

    void handleClaim(Message<String> msg);
}
