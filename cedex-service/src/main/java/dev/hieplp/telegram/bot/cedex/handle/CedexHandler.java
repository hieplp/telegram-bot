package dev.hieplp.telegram.bot.cedex.handle;

import dev.hieplp.telegram.bot.cedex.config.Profile;
import io.vertx.core.eventbus.Message;

import java.util.List;

public interface CedexHandler {
    void handleRegister(Message<List<Profile>> msg);

    void handleClaim(Message<String> msg);
}
