package dev.hieplp.telegram.bot.clayton.service;

import dev.hieplp.telegram.bot.clayton.config.Profile;
import io.vertx.core.Future;

public interface ClaytonService {

    void register(String gameId);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    Future<Profile> login(String id, boolean isClaim);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void claim(String id);

    Future<Void> claimFarming(Profile profile);

    Future<Void> startFarming(Profile profile);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void checkin(String id);

    Future<Void> claimCheckin(Profile profile);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void playGame512(String id);

    Future<Void> startGame512(Profile profile);

    Future<Void> saveGame512(Profile profile, int maxTile);

    Future<Void> endGame512(Profile profile);

}
