package dev.hieplp.telegram.bot.pixel.handle;

import dev.hieplp.telegram.bot.pixel.config.Profile;
import io.vertx.core.eventbus.Message;

import java.util.List;

public interface PixelHandler {
    void handleRegister(Message<List<Profile>> msg);

    void handleClaim(Message<String> msg);

    void handleCheckin(Message<String> msg);

    void handleDailyCombo(Message<String> msg);

    void handleBuyPets(Message<String> msg);
}
