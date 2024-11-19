package dev.hieplp.telegram.bot.toma.handler;

import io.vertx.core.eventbus.Message;

public interface GameHandler {
    void claim(Message<String> msg);

    void claimCheckin(Message<String> msg);

    void claimGames(Message<String> msg);
}
