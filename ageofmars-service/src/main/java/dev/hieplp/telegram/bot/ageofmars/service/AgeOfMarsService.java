package dev.hieplp.telegram.bot.ageofmars.service;

import dev.hieplp.telegram.bot.ageofmars.config.*;
import io.vertx.core.Future;

import java.util.List;

public interface AgeOfMarsService {

    void register(List<Profile> profiles);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    Future<Profile> login(String id);

    Future<Profile> renewAccessToken(Profile profile);

    Future<Profile> renewRefreshToken(Profile profile);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void claim(String id);

    Future<MiningInfo> getMiningInfo(Profile profile);

    Future<Void> startCollector(Profile profile);

    Future<Void> claimCollector(Profile profile);

    Future<Void> claimTaps(Profile profile, Integer taps);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void claimCheckin(String id);

    Future<Boolean> getCheckinStatus(Profile profile);

    Future<Void> checkin(Profile profile);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void claimTasks(String id);

    Future<List<Task>> getTasks(Profile profile);

    Future<String> checkTask(Profile profile, Task task);

    Future<Void> claimTask(Profile profile, Task task);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void upgrade(String id);

    Future<BoostInfo> getBoostInfo(Profile profile);

    Future<Void> upgradeTap(Profile profile, TapInfo tapInfo);

    Future<Void> upgradeCollector(Profile profile, CollectorInfo collectorInfo);

}
