package dev.hieplp.telegram.bot.store;

import dev.hieplp.telegram.bot.entity.GameEntity;
import dev.hieplp.telegram.bot.payload.game.GetGamesReq;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Map;

public interface GameStore {
    GameEntity save(GameEntity entity);

    List<GameEntity> saveAll(List<GameEntity> entities);

    GameEntity findById(String id);

    Page<GameEntity> findAll(GetGamesReq req);

    List<GameEntity> findAll();

    Map<String, GameEntity> getGameMap(List<String> gameIds);

}
