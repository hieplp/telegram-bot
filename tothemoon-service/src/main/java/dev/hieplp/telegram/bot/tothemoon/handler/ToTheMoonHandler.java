package dev.hieplp.telegram.bot.tothemoon.handler;

import dev.hieplp.telegram.bot.tothemoon.config.Profile;
import io.vertx.core.eventbus.Message;

import java.util.List;

public interface ToTheMoonHandler {
    void handleRegister(Message<List<Profile>> msg);

    void handleClaimFarm(Message<String> msg);

    void handleClaimCheckin(Message<String> msg);

    void handleClaimPlanet(Message<String> msg);

    void handleClaimTasks(Message<String> msg);
}
