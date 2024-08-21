package dev.hieplp.telegram.bot.major.handler;

import dev.hieplp.telegram.bot.major.config.Profile;
import io.vertx.core.eventbus.Message;

import java.util.List;

public interface MajorHandler {
    void handleRegister(Message<List<Profile>> msg);

    void handleClaimCheckin(Message<String> msg);

    void handleClaimTasks(Message<String> msg);

    void handleHoldCoin(Message<String> msg);

    void handleSpinRoulette(Message<String> msg);
}
