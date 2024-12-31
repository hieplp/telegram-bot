package dev.hieplp.telegram.bot.uxuy.handler;

import io.vertx.core.eventbus.Message;

public interface GameHandler {

    void claimFarming(Message<String> msg);

    void claimTasks(Message<String> msg);
}
