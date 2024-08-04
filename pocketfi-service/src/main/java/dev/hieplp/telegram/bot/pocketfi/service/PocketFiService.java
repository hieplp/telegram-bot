package dev.hieplp.telegram.bot.pocketfi.service;

import dev.hieplp.telegram.bot.pocketfi.config.Profile;
import io.vertx.core.Future;

import java.util.List;

public interface PocketFiService {
    void register(List<Profile> profiles);

    void claim(String id);

    Future<Profile> getMining(String id);

    Future<Profile> claimMining(String id);

    Future<Void> claimDaily(String id);
}
