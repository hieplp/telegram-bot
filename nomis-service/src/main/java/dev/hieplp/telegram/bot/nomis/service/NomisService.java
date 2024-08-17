package dev.hieplp.telegram.bot.nomis.service;

import dev.hieplp.telegram.bot.nomis.config.Profile;
import io.vertx.core.Future;

import java.util.List;

public interface NomisService {

    void register(List<Profile> profiles);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    Future<Profile> login(String id);

    Future<Profile> getNomisProfile(Profile profile);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void claimFarm(String id);

    Future<Void> startFarm(Profile profile);

    Future<Void> claimFarm(Profile profile);

}
