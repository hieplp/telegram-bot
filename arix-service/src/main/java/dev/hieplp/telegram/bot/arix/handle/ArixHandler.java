package dev.hieplp.telegram.bot.arix.handle;

import dev.hieplp.telegram.bot.arix.config.Profile;
import io.vertx.core.eventbus.Message;

import java.util.List;

public interface ArixHandler {
    void handleRegister(Message<List<Profile>> msg);

    void handleClaim(Message<String> msg);
}
