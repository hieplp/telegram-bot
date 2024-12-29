package dev.hieplp.telegram.bot.etherdrop.handler;

import io.vertx.core.eventbus.Message;

public interface GameHandler {

    void claimDailyBonus(Message<String> msg);

    void claimWelcomeBonus(Message<String> msg);

    void claimTasks(Message<String> msg);

    void placeOrders(Message<String> msg);

}
