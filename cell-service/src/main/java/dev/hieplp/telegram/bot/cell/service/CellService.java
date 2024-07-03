package dev.hieplp.telegram.bot.cell.service;

import dev.hieplp.telegram.bot.cell.config.Profile;
import io.vertx.core.Future;

import java.util.List;

public interface CellService {
    void register(List<Profile> profiles);

    void claim(String id);

    Future<Profile> getSession(String id);

    Future<Profile> claimStorage(String id);

    Future<Profile> claimTaps(String id);
}
