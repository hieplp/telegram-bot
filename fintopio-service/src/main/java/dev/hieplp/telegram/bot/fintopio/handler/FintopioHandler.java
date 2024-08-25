package dev.hieplp.telegram.bot.fintopio.handler;

import dev.hieplp.telegram.bot.fintopio.config.Profile;
import io.vertx.core.eventbus.Message;

import java.util.List;

public interface FintopioHandler {
    void handleRegister(Message<List<Profile>> msg);

    void handleClaimMining(Message<String> msg);

    void handleClaimCheckin(Message<String> msg);
}
