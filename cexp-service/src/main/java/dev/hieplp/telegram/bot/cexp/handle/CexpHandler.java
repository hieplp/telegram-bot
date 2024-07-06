package dev.hieplp.telegram.bot.cexp.handle;

import dev.hieplp.telegram.bot.cexp.config.Profile;
import io.vertx.core.eventbus.Message;

import java.util.List;

public interface CexpHandler {
    void handleRegister(Message<List<Profile>> msg);

    void handleClaim(Message<String> msg);

    void handleClaimTasks(Message<String> msg);
}
