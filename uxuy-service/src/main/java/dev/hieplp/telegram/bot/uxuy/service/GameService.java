package dev.hieplp.telegram.bot.uxuy.service;

import dev.hieplp.telegram.bot.uxuy.common.model.Profile;
import io.vertx.core.Future;


public interface GameService {

    Future<Profile> login(String id);

    void claimFarming(String id);

    void claimTasks(String id);

}
