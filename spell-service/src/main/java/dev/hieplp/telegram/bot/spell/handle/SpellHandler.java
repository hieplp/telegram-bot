package dev.hieplp.telegram.bot.spell.handle;

import dev.hieplp.telegram.bot.spell.config.Profile;
import io.vertx.core.eventbus.Message;

import java.util.List;

public interface SpellHandler {
    void handleRegister(Message<List<Profile>> msg);

    void handleClaim(Message<String> msg);
}
