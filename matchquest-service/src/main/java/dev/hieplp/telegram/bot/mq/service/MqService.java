package dev.hieplp.telegram.bot.mq.service;

import dev.hieplp.telegram.bot.mq.config.Profile;
import io.vertx.core.Future;

import java.util.List;

public interface MqService {
    void register(List<Profile> profiles);

    void claim(String id);

    io.vertx.core.Future<Profile> login(String id);

    Future<Profile> getReward(String id);

    Future<Profile> claimReward(String id);

    Future<Profile> startFarming(String id);
}
