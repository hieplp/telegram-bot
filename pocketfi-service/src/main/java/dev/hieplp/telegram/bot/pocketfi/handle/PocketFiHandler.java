package dev.hieplp.telegram.bot.pocketfi.handle;

import dev.hieplp.telegram.bot.pocketfi.config.Profile;
import io.vertx.core.eventbus.Message;

import java.util.List;

public interface PocketFiHandler {
    void handleRegister(Message<List<Profile>> msg);

    void handleClaim(Message<String> msg);
}
