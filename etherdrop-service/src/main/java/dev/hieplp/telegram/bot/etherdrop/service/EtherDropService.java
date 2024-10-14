package dev.hieplp.telegram.bot.etherdrop.service;

import dev.hieplp.telegram.bot.etherdrop.config.Profile;
import dev.hieplp.telegram.bot.etherdrop.config.Task;
import io.vertx.core.Future;

import java.util.List;

public interface EtherDropService {

    void register(String gameId);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    Future<Profile> login(String id);


    Future<Profile> getUserInfo(Profile profile);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void checkIn(String id);

    Future<Void> claimCheckIn(Profile profile);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void claimTasks(String id);

    Future<List<Task>> getTasks(Profile profile);

    Future<Void> startTask(Profile profile, Task task);

    Future<Void> claimTask(Profile profile, Task task);

}
