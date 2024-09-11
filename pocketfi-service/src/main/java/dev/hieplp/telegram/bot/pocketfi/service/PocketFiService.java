package dev.hieplp.telegram.bot.pocketfi.service;

import dev.hieplp.telegram.bot.pocketfi.config.Profile;
import io.vertx.core.Future;

public interface PocketFiService {
    void register(String gameId);

    void claim(String id);

    Future<Profile> getMining(String id);

    Future<Profile> claimMining(String id);

    Future<Void> claimDaily(String id);
}
