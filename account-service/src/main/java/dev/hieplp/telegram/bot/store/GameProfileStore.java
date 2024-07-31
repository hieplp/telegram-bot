package dev.hieplp.telegram.bot.store;

import dev.hieplp.telegram.bot.entity.GameEntity;
import dev.hieplp.telegram.bot.entity.GameProfileEntity;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface GameProfileStore {
    GameProfileEntity save(GameProfileEntity entity);

    List<GameProfileEntity> saveAll(List<GameProfileEntity> entities);

    List<GameProfileEntity> findAll(String gameId, Set<String> profileIds);

    List<GameProfileEntity> findAllByGame(GameEntity game);

    Optional<GameProfileEntity> findById(String gameId, String profileId);
}
