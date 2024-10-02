package dev.hieplp.telegram.bot.freedogs.service;

import dev.hieplp.telegram.bot.freedogs.config.Profile;
import dev.hieplp.telegram.bot.freedogs.config.Task;
import io.vertx.core.Future;

import java.util.List;

public interface FreeDogsService {

    void register(String gameId);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    Future<Profile> login(String id);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void claimCoin(String id);

    Future<Profile> getMiningInfo(Profile profile);

    Future<Profile> getGameInfo(Profile profile);

    Future<Void> claimCoin(Profile profile, int collectAmount);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void claimTasks(String id);

    Future<List<Task>> getTasks(Profile profile);

    Future<Void> claimTask(Profile profile, Task task);

}
