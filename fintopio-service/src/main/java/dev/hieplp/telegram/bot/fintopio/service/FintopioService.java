package dev.hieplp.telegram.bot.fintopio.service;

import dev.hieplp.telegram.bot.fintopio.config.MiningInfo;
import dev.hieplp.telegram.bot.fintopio.config.Profile;
import io.vertx.core.Future;

import java.util.List;

public interface FintopioService {

    void register(List<Profile> profiles);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    Future<Profile> login(String id);

    Future<Profile> getProfile(Profile profile);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void claim(String id);

    Future<MiningInfo> getMiningInfo(Profile profile);

    Future<Void> claimMining(Profile profile);

    Future<Void> startMining(Profile profile);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void claimCheckin(String id);

    Future<Void> checkin(Profile profile);

}
