package dev.hieplp.telegram.bot.spell.service;

import dev.hieplp.telegram.bot.spell.config.Profile;
import io.vertx.core.Future;

import java.util.List;


public interface SpellService {
    void register(List<Profile> profiles);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void claim(String id);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    Future<Profile> getUserInfo(String id);
}
