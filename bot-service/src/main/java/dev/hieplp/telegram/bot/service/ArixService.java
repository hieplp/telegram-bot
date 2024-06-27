package dev.hieplp.telegram.bot.service;

import dev.hieplp.telegram.bot.common.model.ArixProfile;
import io.vertx.core.Future;

import java.util.List;

public interface ArixService {
    void register(List<ArixProfile> arixProfiles);

    void claim(String phone);

    void claim(String phone, ArixProfile profile);

    Future<ArixProfile> getUser(String phone, ArixProfile profile);
}
