package dev.hieplp.telegram.bot.banana.handler;

import dev.hieplp.telegram.bot.banana.config.Profile;
import io.vertx.core.eventbus.Message;

import java.util.List;

public interface BananaHandler {
    void handleRegister(Message<List<Profile>> msg);

    void handleClaimClicks(Message<String> msg);

    void handleClaimLottery(Message<String> msg);

    void handleSwapBanana(Message<String> msg);
}
