package dev.hieplp.telegram.bot.kolo.handler;

import dev.hieplp.telegram.bot.kolo.config.Profile;
import io.vertx.core.eventbus.Message;

import java.util.List;

public interface KoloHandler {
    void handleRegister(Message<List<Profile>> msg);

    void handleClaim(Message<String> msg);

    void handleCheckin(Message<String> msg);

    void handleClaimTasks(Message<String> msg);
}
