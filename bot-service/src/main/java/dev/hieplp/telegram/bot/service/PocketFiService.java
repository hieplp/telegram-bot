package dev.hieplp.telegram.bot.service;

import dev.hieplp.telegram.bot.common.model.PocketFiProfile;

import java.util.List;

public interface PocketFiService {
    void register(List<PocketFiProfile> pocketFiProfiles);

    void claim(String phone);

    void claim(String phone, PocketFiProfile profile);

    void getUserMining(String phone, PocketFiProfile profile);
}
