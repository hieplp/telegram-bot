package dev.hieplp.telegram.bot.gamee.handle;

import dev.hieplp.telegram.bot.gamee.config.Profile;
import io.vertx.core.eventbus.Message;

import java.util.List;

public interface GameeHandler {
    void handleRegister(Message<List<Profile>> msg);

    void handleClaim(Message<String> msg);

    void handleClaimActivities(Message<String> msg);
}
