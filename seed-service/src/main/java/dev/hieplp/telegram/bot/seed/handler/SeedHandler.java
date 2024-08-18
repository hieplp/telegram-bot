package dev.hieplp.telegram.bot.seed.handler;

import dev.hieplp.telegram.bot.seed.config.Profile;
import io.vertx.core.eventbus.Message;

import java.util.List;

public interface SeedHandler {
    void handleRegister(Message<List<Profile>> msg);

    void handleClaimFarm(Message<String> msg);

    void handleClaimCheckin(Message<String> msg);
}
