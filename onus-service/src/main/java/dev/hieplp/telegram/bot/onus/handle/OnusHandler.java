package dev.hieplp.telegram.bot.onus.handle;

import dev.hieplp.telegram.bot.onus.config.Profile;
import io.vertx.core.eventbus.Message;

import java.util.List;

public interface OnusHandler {
    void handleRegister(Message<List<Profile>> msg);

    void handleClaim(Message<String> msg);
}
