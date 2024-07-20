package dev.hieplp.telegram.bot.store;

import dev.hieplp.telegram.bot.entity.GameEntity;
import dev.hieplp.telegram.bot.payload.game.GetGamesReq;
import org.springframework.data.domain.Page;

import java.util.List;

public interface GameStore {
    GameEntity save(GameEntity entity);

    GameEntity findById(String id);

    Page<GameEntity> findAll(GetGamesReq req);

    List<GameEntity> findAll();
}
