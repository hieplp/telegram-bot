package dev.hieplp.telegram.bot.timefarm.handle;

import dev.hieplp.telegram.bot.timefarm.config.Profile;
import io.vertx.core.eventbus.Message;

import java.util.List;

public interface TimeFarmHandler {
    void handleRegister(Message<List<Profile>> msg);

    void handleClaim(Message<String> msg);
}
