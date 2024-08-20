package dev.hieplp.telegram.bot.mq.service;

import dev.hieplp.telegram.bot.mq.config.Game;
import dev.hieplp.telegram.bot.mq.config.Profile;
import io.vertx.core.Future;

import java.util.List;

public interface MqService {
    void register(List<Profile> profiles);

    void claim(String id);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    Future<Profile> login(String id);

    Future<Void> getProfile(Profile profile);

    Future<Void> getBalance(Profile profile);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    Future<Profile> getReward(String id);

    Future<Profile> claimReward(String id);

    Future<Profile> startFarming(String id);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void claimGames(String id);

    Future<Integer> getGameRule(Profile profile);

    Future<Game> playGame(Profile profile);

    Future<Void> claimGame(Profile profile, Game game);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
}
