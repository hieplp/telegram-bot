package dev.hieplp.telegram.bot.bump.handle;

import dev.hieplp.telegram.bot.bump.config.Profile;
import io.vertx.core.eventbus.Message;

import java.util.List;

public interface BumpHandler {
    void handleRegister(Message<List<Profile>> msg);

    void handleClaim(Message<String> msg);
}
