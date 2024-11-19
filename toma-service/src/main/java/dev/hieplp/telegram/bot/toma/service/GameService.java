package dev.hieplp.telegram.bot.toma.service;

import dev.hieplp.telegram.bot.toma.common.model.BalanceInfo;
import dev.hieplp.telegram.bot.toma.common.model.Profile;
import io.vertx.core.Future;


public interface GameService {

    Future<Profile> login(String id);

    Future<BalanceInfo> getBalance(Profile profile);

    void claim(String id);

    void claimCheckin(String id);

    void claimGames(String id);
}
