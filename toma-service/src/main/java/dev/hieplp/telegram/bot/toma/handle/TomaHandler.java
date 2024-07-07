package dev.hieplp.telegram.bot.toma.handle;

import dev.hieplp.telegram.bot.toma.config.Profile;
import io.vertx.core.eventbus.Message;

import java.util.List;

public interface TomaHandler {
    void handleRegister(Message<List<Profile>> msg);

    void handleClaim(Message<String> msg);

    void handlePlay(Message<String> msg);
}
