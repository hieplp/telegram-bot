package dev.hieplp.telegram.bot.seed.service;

import dev.hieplp.telegram.bot.seed.config.Profile;
import io.vertx.core.Future;

import java.util.List;

public interface SeedService {

    void register(List<Profile> profiles);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    Future<Profile> getUserInfo(Profile profile);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void claim(String profileId);

    Future<Boolean> getClaimStatus(Profile profile);

    Future<Void> claimFarm(Profile profile);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void checkin(String profileId);

    Future<Void> claimCheckin(Profile profile);

    Future<List<String>> getCheckinStreak(Profile profile);

    Future<Void> claimCheckinStreak(Profile profile);

}
