package dev.hieplp.telegram.bot.mq.handle;

import dev.hieplp.telegram.bot.mq.config.Profile;
import io.vertx.core.eventbus.Message;

import java.util.List;

public interface MqHandler {
    void handleRegister(Message<List<Profile>> msg);

    void handleClaim(Message<String> msg);

    void handleClaimGames(Message<String> msg);
}
