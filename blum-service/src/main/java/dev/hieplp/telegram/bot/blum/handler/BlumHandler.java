package dev.hieplp.telegram.bot.blum.handler;

import dev.hieplp.telegram.bot.blum.config.Profile;
import io.vertx.core.eventbus.Message;

import java.util.List;

public interface BlumHandler {
    void handleRegister(Message<List<Profile>> msg);

    void handleClaim(Message<String> msg);

    void handleCheckin(Message<String> msg);

    void handleClaimTasks(Message<String> msg);

    void handlePlayAllGames(Message<String> msg);
}
