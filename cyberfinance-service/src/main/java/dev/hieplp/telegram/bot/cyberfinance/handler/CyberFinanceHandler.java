package dev.hieplp.telegram.bot.cyberfinance.handler;

import dev.hieplp.telegram.bot.cyberfinance.config.Profile;
import io.vertx.core.eventbus.Message;

import java.util.List;

public interface CyberFinanceHandler {
    void handleRegister(Message<List<Profile>> msg);

    void handleClaimMining(Message<String> msg);

    void handleClaimTasks(Message<String> msg);

    void handleWatchAds(Message<String> msg);

    void handleBoost(Message<String> msg);
}
