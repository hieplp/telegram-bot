package dev.hieplp.telegram.bot.service;

import dev.hieplp.telegram.bot.common.model.CedexProfile;
import io.vertx.core.Future;

import java.util.List;

public interface CedexService {
    void register(List<CedexProfile> cedexProfiles);

    void claim(String phone);

    Future<CedexProfile> getUserInfo(String phone, CedexProfile profile);

    Future<CedexProfile> claim(String phone, CedexProfile profile);

    Future<CedexProfile> start(String phone, CedexProfile profile);
}

