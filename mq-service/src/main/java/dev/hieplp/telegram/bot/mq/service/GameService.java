package dev.hieplp.telegram.bot.mq.service;

import dev.hieplp.telegram.bot.mq.common.model.Profile;
import io.vertx.core.Future;


public interface GameService {

    Future<Profile> login(String id);

    void claim(String id);

    void claimTasks(String id);

    void claimGames(String id);

    Future<Void> claimBooster(Profile profile, String type);
}
