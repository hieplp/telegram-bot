package dev.hieplp.telegram.bot.etherdrop.service;

import dev.hieplp.telegram.bot.etherdrop.common.model.Profile;
import io.vertx.core.Future;


public interface GameService {

    Future<Profile> login(String id);

    void claimWelcomeBonus(String id);

    void claimDailyBonus(String id);

    void claimTasks(String id);

    void placeOrders(String id);

}
