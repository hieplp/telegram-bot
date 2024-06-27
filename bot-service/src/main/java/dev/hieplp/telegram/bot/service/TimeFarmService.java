package dev.hieplp.telegram.bot.service;

import dev.hieplp.telegram.bot.common.model.TimeFarmProfile;
import io.vertx.core.Future;

import java.util.List;

public interface TimeFarmService {
    void register(List<TimeFarmProfile> timeFarmProfiles);

    void claim(String phone);

    Future<TimeFarmProfile> getToken(String phone, TimeFarmProfile profile);
}
