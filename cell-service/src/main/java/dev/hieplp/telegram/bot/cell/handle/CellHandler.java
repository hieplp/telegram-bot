package dev.hieplp.telegram.bot.cell.handle;

import dev.hieplp.telegram.bot.cell.config.Profile;
import io.vertx.core.eventbus.Message;

import java.util.List;

public interface CellHandler {
    void handleRegister(Message<List<Profile>> msg);

    void handleClaim(Message<String> msg);
}
