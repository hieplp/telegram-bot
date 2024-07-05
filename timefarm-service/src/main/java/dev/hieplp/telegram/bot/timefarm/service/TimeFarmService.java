package dev.hieplp.telegram.bot.timefarm.service;

import dev.hieplp.telegram.bot.timefarm.config.Profile;
import io.vertx.core.Future;

import java.util.List;

public interface TimeFarmService {
    void register(List<Profile> profiles);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    void claim(String id);

    Future<Profile> getFarming(String id);

    Future<Profile> claimFarming(String id);

    Future<Profile> startFarming(String id);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    Future<Profile> getToken(String id);
}
