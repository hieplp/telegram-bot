package dev.hieplp.telegram.bot.mozo.handle;

import dev.hieplp.telegram.bot.mozo.config.Profile;
import io.vertx.core.eventbus.Message;

import java.util.List;

public interface MozoHandler {
    void handleRegister(Message<List<Profile>> msg);

    void handleClaim(Message<String> msg);
}
