package dev.hieplp.telegram.bot.midas.handler;

import io.vertx.core.eventbus.Message;

public interface GameHandler {

    void checkin(Message<String> msg);

    void playGames(Message<String> msg);

    void claimTasks(Message<String> msg);
}
