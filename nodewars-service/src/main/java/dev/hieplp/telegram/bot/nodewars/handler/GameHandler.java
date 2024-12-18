package dev.hieplp.telegram.bot.nodewars.handler;

import io.vertx.core.eventbus.Message;

public interface GameHandler {
    void checkin(Message<String> msg);

    void claim(Message<String> msg);

    void claimTasks(Message<String> msg);

    void claimGames(Message<String> msg);
}
