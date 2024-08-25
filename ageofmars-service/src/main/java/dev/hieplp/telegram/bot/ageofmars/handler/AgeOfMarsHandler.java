package dev.hieplp.telegram.bot.ageofmars.handler;

import dev.hieplp.telegram.bot.ageofmars.config.Profile;
import io.vertx.core.eventbus.Message;

import java.util.List;

public interface AgeOfMarsHandler {
    void handleRegister(Message<List<Profile>> msg);

    void handleClaimMining(Message<String> msg);

    void handleClaimCheckin(Message<String> msg);

    void handleClaimTasks(Message<String> msg);

    void handleUpgrade(Message<String> msg);
}
