package dev.hieplp.telegram.bot.tabizoo.handler;

import dev.hieplp.telegram.bot.tabizoo.config.Profile;
import io.vertx.core.eventbus.Message;

import java.util.List;

public interface TabiZooHandler {
    void handleRegister(Message<List<Profile>> msg);

    void handleClaimFarm(Message<String> msg);

    void handleClaimCheckin(Message<String> msg);

    void handleUpgradeFarm(Message<String> msg);

    void handleClaimTasks(Message<String> msg);
}
