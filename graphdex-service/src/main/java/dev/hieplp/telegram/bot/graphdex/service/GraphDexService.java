package dev.hieplp.telegram.bot.graphdex.service;

import dev.hieplp.telegram.bot.graphdex.config.Profile;
import dev.hieplp.telegram.bot.graphdex.config.Task;
import io.vertx.core.Future;

import java.util.List;

public interface GraphDexService {

    void register(String gameId);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    Future<Profile> login(String id);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void claimJob(String id);

    Future<Profile> getLatestJob(Profile profile);

    Future<Void> claimJob(Profile profile);

    Future<Void> startJob(Profile profile);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void claimTasks(String id);

    Future<List<Task>> getTasks(Profile profile, String type);

    Future<Void> startTask(Profile profile, Task task);

    Future<Void> claimTask(Profile profile, Task task);

}
