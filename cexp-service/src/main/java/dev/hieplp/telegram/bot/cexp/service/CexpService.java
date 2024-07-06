package dev.hieplp.telegram.bot.cexp.service;

import dev.hieplp.telegram.bot.cexp.config.Profile;
import dev.hieplp.telegram.bot.cexp.config.Task;
import io.vertx.core.Future;

import java.util.List;

public interface CexpService {
    void register(List<Profile> profiles);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    void claim(String id);

    Future<Profile> claimFarming(String id);

    Future<Profile> startFarming(String id);

    Future<Profile> claimTaps(String id);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    void claimTasks(String id);

    Future<List<Task>> getTasks(String id);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    Future<Profile> getUserInfo(String id);
}
