package dev.hieplp.telegram.bot.arena.handler;

import dev.hieplp.telegram.bot.arena.config.Profile;
import io.vertx.core.eventbus.Message;

import java.util.List;

public interface ArenaHandler {
    void handleRegister(Message<List<Profile>> msg);

    void handleClaim(Message<String> msg);
}
