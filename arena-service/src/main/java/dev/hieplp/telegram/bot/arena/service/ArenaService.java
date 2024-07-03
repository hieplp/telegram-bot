package dev.hieplp.telegram.bot.arena.service;

import dev.hieplp.telegram.bot.arena.config.Profile;
import io.vertx.core.Future;

import java.util.List;

public interface ArenaService {
    void register(List<Profile> profiles);

    void claim(String id);

    Future<Profile> getUserInfo(String id);

    Future<Profile> claimFarm(String id);
}
