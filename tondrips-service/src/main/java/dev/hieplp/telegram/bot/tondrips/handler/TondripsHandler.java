package dev.hieplp.telegram.bot.tondrips.handler;

import dev.hieplp.telegram.bot.tondrips.config.Profile;
import io.vertx.core.eventbus.Message;

import java.util.List;

public interface TondripsHandler {
    void handleRegister(Message<List<Profile>> msg);

    void handleClaimMining(Message<String> msg);

    void handleClaimTasks(Message<String> msg);
}
