package dev.hieplp.telegram.bot.service;

import dev.hieplp.telegram.bot.common.model.PocketFiProfile;
import io.vertx.core.Future;

import java.util.List;

public interface PocketFiService {
    void register(List<PocketFiProfile> pocketFiProfiles);

    void claim(String phone);

    void claim(String phone, PocketFiProfile profile);

    Future<PocketFiProfile> getUserMining(String phone, PocketFiProfile profile);
}
