package dev.hieplp.telegram.bot.taman.service;

import dev.hieplp.telegram.bot.taman.config.Profile;
import dev.hieplp.telegram.bot.taman.config.Quest;
import dev.hieplp.telegram.bot.taman.config.Task;
import io.vertx.core.Future;

import java.util.List;

public interface TamanService {

    void register(List<Profile> profiles);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void claimFarm(String id);

    Future<Profile> getMiningInfo(Profile profile);

    Future<Void> claimFarm(Profile profile);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void claimTasks(String id);

    Future<List<Quest>> getQuests(Profile profile);

    Future<Void> returnQuest(Profile profile, Quest quest);

    Future<Void> doTask(Profile profile, Task task);

}
