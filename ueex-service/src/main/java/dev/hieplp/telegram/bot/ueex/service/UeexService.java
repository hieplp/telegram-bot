package dev.hieplp.telegram.bot.ueex.service;

import dev.hieplp.telegram.bot.ueex.config.Egg;
import dev.hieplp.telegram.bot.ueex.config.Profile;
import dev.hieplp.telegram.bot.ueex.config.SceneInfo;
import io.vertx.core.Future;

import java.util.List;

public interface UeexService {

    void register(String gameId);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    Future<Profile> login(String id);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void claim(String id);

    Future<Void> getAssets(Profile profile);

    Future<List<SceneInfo>> getSceneInfo(Profile profile);

    Future<Void> claimScene(Profile profile, SceneInfo sceneInfo);

    Future<Void> claimEgg(Profile profile, Egg egg);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
}
