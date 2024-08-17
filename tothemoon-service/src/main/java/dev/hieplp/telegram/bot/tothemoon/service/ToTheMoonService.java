package dev.hieplp.telegram.bot.tothemoon.service;

import dev.hieplp.telegram.bot.tothemoon.config.Planet;
import dev.hieplp.telegram.bot.tothemoon.config.Profile;
import dev.hieplp.telegram.bot.tothemoon.config.Task;
import io.vertx.core.Future;

import java.util.List;

public interface ToTheMoonService {

    void register(List<Profile> profiles);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    Future<Profile> login(String id);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void checkin(String id);

    Future<Void> claimCheckin(Profile profile);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void claimFarm(String id);

    Future<Void> startFarm(Profile profile);

    Future<Void> claimFarm(Profile profile);


    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void explore(String id);

    Future<List<Planet>> getPlanets(Profile profile);

    Future<Void> claimPlanet(Profile profile, Planet planet);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void claimTasks(String id);

    Future<Void> visitTaskSS(Profile profile);

    Future<List<Task>> getTasks(Profile profile);

    Future<Integer> checkTask(Profile profile, Task task);

    Future<Void> claimTask(Profile profile, Task task);

}
