package dev.hieplp.telegram.bot.yescoin.service;

import dev.hieplp.telegram.bot.yescoin.common.model.Profile;
import io.vertx.core.Future;


public interface GameService {

    Future<Profile> login(String id);

    void claimOffline(String id);

    void claimCoins(String id);
}
