package dev.hieplp.telegram.bot.notpixel.service;

import dev.hieplp.telegram.bot.notpixel.config.MineInfo;
import dev.hieplp.telegram.bot.notpixel.config.Profile;
import dev.hieplp.telegram.bot.notpixel.config.Task;
import io.vertx.core.Future;

import java.util.List;

public interface NotPixelService {

    void register(String gameId);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    Future<Profile> login(String id);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void paint(String id);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void mine(String id);

    Future<MineInfo> getMineInfo(Profile profile);

    Future<Void> claimMine(Profile profile);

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
