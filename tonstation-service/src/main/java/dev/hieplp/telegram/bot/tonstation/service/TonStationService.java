package dev.hieplp.telegram.bot.tonstation.service;

import dev.hieplp.telegram.bot.tonstation.config.FarmInfo;
import dev.hieplp.telegram.bot.tonstation.config.Profile;
import dev.hieplp.telegram.bot.tonstation.config.Task;
import io.vertx.core.Future;

import java.util.List;

public interface TonStationService {

    void register(String gameId);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    Future<Profile> login(String id);

    Future<Profile> renewRefreshToken(Profile profile);

    Future<Profile> renewAccessToken(Profile profile);

    Future<Profile> getUserInfo(Profile profile);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void farm(String id);

    Future<FarmInfo> getFarmInfo(Profile profile);

    Future<Void> claimFarm(Profile profile, String farmId);

    Future<Void> startFarm(Profile profile);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void claimTasks(String id);

    Future<List<Task>> getTasks(Profile profile);

    Future<Void> startTask(Profile profile, Task task);

    Future<Void> claimTask(Profile profile, Task task);

}
