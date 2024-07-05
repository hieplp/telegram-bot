package dev.hieplp.telegram.bot.arix.service;

import dev.hieplp.telegram.bot.arix.config.Profile;
import io.vertx.core.Future;

import java.util.List;

public interface ArixService {
    void register(List<Profile> profiles);

    void claim(String id);

    Future<Profile> getUserInfo(String id);

    Future<Profile> claimFarming(String id);
}
