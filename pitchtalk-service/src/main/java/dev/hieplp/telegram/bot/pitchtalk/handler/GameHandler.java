package dev.hieplp.telegram.bot.pitchtalk.handler;

import io.vertx.core.eventbus.Message;

public interface GameHandler {
    void farm(Message<String> msg);

    void tasks(Message<String> msg);
}
