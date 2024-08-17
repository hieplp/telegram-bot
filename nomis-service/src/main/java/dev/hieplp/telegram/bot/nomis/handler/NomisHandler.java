package dev.hieplp.telegram.bot.nomis.handler;

import dev.hieplp.telegram.bot.nomis.config.Profile;
import io.vertx.core.eventbus.Message;

import java.util.List;

public interface NomisHandler {
    void handleRegister(Message<List<Profile>> msg);

    void handleClaimFarm(Message<String> msg);
}
