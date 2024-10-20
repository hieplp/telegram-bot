package dev.hieplp.telegram.bot.frogfarm.handler;

import io.vertx.core.eventbus.Message;

public interface GameHandler {
    void checkIn(Message<String> msg);

    void claimReward(Message<String> msg);

    void tasks(Message<String> msg);
}
