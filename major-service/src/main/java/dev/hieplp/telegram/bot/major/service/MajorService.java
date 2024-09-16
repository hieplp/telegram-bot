package dev.hieplp.telegram.bot.major.service;

import dev.hieplp.telegram.bot.major.config.Profile;
import dev.hieplp.telegram.bot.major.config.Task;
import io.vertx.core.Future;

import java.util.List;

public interface MajorService {

    void register(String gameId);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    Future<Profile> login(String id);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void checkin(String id);

    Future<Void> claimCheckin(Profile profile);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void claimTasks(String id);

    Future<List<Task>> getTasks(Profile profile, boolean type);

    Future<Void> claimTask(Profile profile, Task task);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void holdCoin(String id);

    void spinRoulette(String id);

    void swipeCoin(String id);

    void puzzleDurov(String id);

}
