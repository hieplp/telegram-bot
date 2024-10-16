package dev.hieplp.telegram.bot.leapapp.handler;

import io.vertx.core.eventbus.Message;

public interface GameHandler {
    void checkIn(Message<String> msg);

    void claimHourlyReward(Message<String> msg);

    void playGames(Message<String> msg);

    void tasks(Message<String> msg);
}
