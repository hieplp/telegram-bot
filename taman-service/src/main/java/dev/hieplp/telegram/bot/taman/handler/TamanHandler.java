package dev.hieplp.telegram.bot.taman.handler;

import dev.hieplp.telegram.bot.taman.config.Profile;
import io.vertx.core.eventbus.Message;

import java.util.List;

public interface TamanHandler {
    void handleRegister(Message<List<Profile>> msg);

    void handleClaimFarm(Message<String> msg);

    void handleClaimCheckin(Message<String> msg);

    void handleClaimPlanet(Message<String> msg);

    void handleClaimTasks(Message<String> msg);
}
