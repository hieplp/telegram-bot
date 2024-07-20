package dev.hieplp.telegram.bot.store.impl;

import dev.hieplp.telegram.bot.common.exception.NotFoundException;
import dev.hieplp.telegram.bot.entity.GameEntity;
import dev.hieplp.telegram.bot.payload.game.GetGamesReq;
import dev.hieplp.telegram.bot.repository.GameRepository;
import dev.hieplp.telegram.bot.store.GameStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class GameStoreImpl implements GameStore {

    private final GameRepository repository;

    @Override
    public GameEntity save(GameEntity entity) {
        log.info("Save game entity: {}", entity);
        return repository.save(entity);
    }

    @Override
    public GameEntity findById(String id) {
        log.info("Find game by id: {}", id);
        return repository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Game: {} not found", id);
                    return new NotFoundException("Game not found");
                });
    }

    @Override
    public Page<GameEntity> findAll(GetGamesReq req) {
        log.info("Find all games by request: {}", req);
        return repository.findAll(req.toPageable());
    }

    @Override
    public List<GameEntity> findAll() {
        log.info("Find all games");
        return repository.findAll();
    }
}
