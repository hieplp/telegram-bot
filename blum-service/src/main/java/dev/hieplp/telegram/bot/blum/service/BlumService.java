package dev.hieplp.telegram.bot.blum.service;

import dev.hieplp.telegram.bot.blum.config.Profile;
import dev.hieplp.telegram.bot.blum.config.Task;
import io.vertx.core.Future;

import java.util.List;

public interface BlumService {
    void register(List<Profile> profiles);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void claim(String id);

    Future<Profile> getBalance(Profile profile);

    Future<Void> claimFarming(Profile profile);

    Future<Profile> startFarming(Profile profile);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void checkin(String id);

    Future<Boolean> getCheckinStatus(Profile profile);

    Future<Void> claimCheckin(Profile profile);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void claimTasks(String id);

    Future<List<Task>> getTasks(Profile profile);

    Future<Void> claimTask(Profile profile, String taskId);

    Future<Void> startTask(Profile profile, String taskId);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void playAllGames(String id);

    Future<String> playGame(Profile profile);

    Future<Void> claimGame(Profile profile, String gameId);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    Future<Profile> login(String id);

    Future<Profile> renewRefreshToken(Profile profile);

    Future<Profile> renewAccessToken(Profile profile);
}
