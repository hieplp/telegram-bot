package dev.hieplp.telegram.bot.toma.service;

import dev.hieplp.telegram.bot.toma.config.Profile;
import io.vertx.core.Future;

import java.util.List;

public interface TomaService {
    void register(List<Profile> profiles);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    Future<Profile> login(String id);

    Future<Profile> getBalance(String id);

    Future<Profile> getAuthBalance(String id);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    void claim(String id);

    Future<Profile> startFarming(String id);

    Future<Profile> endFarming(String id);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    Future<Profile> checkin(String id);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    void playGame(String id);

    Future<Void> startGame(String id);

    Future<Void> endGame(String id);
}
