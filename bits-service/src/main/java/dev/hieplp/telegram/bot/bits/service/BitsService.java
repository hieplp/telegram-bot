package dev.hieplp.telegram.bot.bits.service;

import dev.hieplp.telegram.bot.bits.config.Profile;
import dev.hieplp.telegram.bot.bits.config.Task;
import io.vertx.core.Future;

import java.util.List;

public interface BitsService {

    void register(String gameId);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    Future<Profile> login(String id);


    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void trade(String id);

    Future<Profile> getTrade(Profile profile);

    Future<Void> trade(Profile profile);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void checkIn(String id);

    Future<Integer> getCheckIn(Profile profile);

    Future<Void> checkIn(Profile profile, Integer position);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void claimTasks(String id);

    Future<List<Task>> getTasks(Profile profile);

    Future<Void> startTask(Profile profile, Task task);

    Future<Void> claimTask(Profile profile, Task task);

}
