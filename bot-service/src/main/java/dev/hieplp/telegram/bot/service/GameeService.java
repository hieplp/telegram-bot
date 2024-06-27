package dev.hieplp.telegram.bot.service;

import dev.hieplp.telegram.bot.common.model.GameeProfile;

import java.util.List;

public interface GameeService {
    void register(List<GameeProfile> gameeProfiles);

    void claim(String phone);
}
