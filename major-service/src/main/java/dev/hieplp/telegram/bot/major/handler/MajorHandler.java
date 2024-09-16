package dev.hieplp.telegram.bot.major.handler;

import io.vertx.core.eventbus.Message;

public interface MajorHandler {
    void handleRegister(Message<String> msg);

    void handleClaimCheckin(Message<String> msg);

    void handleClaimTasks(Message<String> msg);

    void handleHoldCoin(Message<String> msg);

    void handleSpinRoulette(Message<String> msg);

    void handleSwipeCoin(Message<String> msg);

    void handlePuzzleDurov(Message<String> msg);
}
