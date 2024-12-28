package dev.hieplp.telegram.bot.midas.service;

import dev.hieplp.telegram.bot.midas.common.model.Profile;
import io.vertx.core.Future;


public interface GameService {

    Future<Profile> login(String id);

    void checkin(String id);

    void playGames(String id);

    void claimTasks(String id);
}
