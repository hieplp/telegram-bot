package dev.hieplp.telegram.bot.gamee.service;

import dev.hieplp.telegram.bot.gamee.config.Profile;
import io.vertx.core.Future;
import io.vertx.core.json.JsonObject;

import java.util.List;

public interface GameeService {
    void register(List<Profile> profiles);

    void claim(String id);

    Future<Profile> login(String id);

    Future<Profile> handleMining(String id);

    Future<JsonObject> getMining(String id);

    Future<Profile> startMining(String id);

    Future<Profile> claimMining(String id);
}
