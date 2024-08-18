package dev.hieplp.telegram.bot.moonberg.handler;

import dev.hieplp.telegram.bot.moonberg.config.Profile;
import io.vertx.core.eventbus.Message;

import java.util.List;

public interface MoonbergHandler {
    void handleRegister(Message<List<Profile>> msg);

    void handleClaimCheckin(Message<String> msg);
}
