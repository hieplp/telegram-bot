package dev.hieplp.telegram.bot.pixel.service;

import dev.hieplp.telegram.bot.pixel.config.DailyCombo;
import dev.hieplp.telegram.bot.pixel.config.Pet;
import dev.hieplp.telegram.bot.pixel.config.Profile;
import io.vertx.core.Future;

import java.util.List;

public interface PixelService {
    void register(List<Profile> profiles);

    Future<Profile> getUserInfo(String id);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    void claim(String id);

    Future<Profile> getMining(String id);

    Future<Profile> claimMining(String id);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    void checkin(String id);

    Future<Boolean> getDaily(String id);

    Future<Profile> claimDaily(String id);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    void dailyCombo(String id);

    Future<DailyCombo> getDailyCombo(String id);

    Future<Profile> claimDailyCombo(String id, DailyCombo combo);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    void buyPets(String id);

    Future<List<Pet>> getPets(String id);

}
