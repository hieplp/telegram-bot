package dev.hieplp.telegram.bot.bump.service;

import dev.hieplp.telegram.bot.bump.config.Profile;
import io.vertx.core.Future;

import java.util.List;

public interface BumpService {
    void register(List<Profile> profiles);

    void claim(String id);

    Future<Profile> login(String id);

    Future<Profile> getFarming(String id);

    Future<Profile> handleFarming(String id);

    Future<Profile> startFarming(String id);

    Future<Profile> finishFarming(String id);

    Future<Profile> checkIn(String id);
}
