package dev.hieplp.telegram.bot.store;

import dev.hieplp.telegram.bot.entity.GameProfileEntity;

import java.util.List;

public interface GameProfileStore {
    GameProfileEntity save(GameProfileEntity entity);

    List<GameProfileEntity> saveAll(List<GameProfileEntity> entities);
}
