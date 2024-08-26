package dev.hieplp.telegram.bot.store.impl;

import dev.hieplp.telegram.bot.common.exception.NotFoundException;
import dev.hieplp.telegram.bot.common.utils.SpecUtils;
import dev.hieplp.telegram.bot.entity.GameEntity;
import dev.hieplp.telegram.bot.payload.game.GetGamesReq;
import dev.hieplp.telegram.bot.repository.GameRepository;
import dev.hieplp.telegram.bot.store.GameStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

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
    public List<GameEntity> saveAll(List<GameEntity> entities) {
        log.info("Save all game entities: {}", entities);
        return repository.saveAll(entities);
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

        final var where = new LinkedList<Specification<GameEntity>>();

        if (Objects.nonNull(req.getName())) {
            where.add(SpecUtils.like("name", req.getName().toUpperCase(Locale.ROOT)));
        }

        final var spec = SpecUtils.where(where);
        return Objects.isNull(spec)
                ? repository.findAll(req.toPageable())
                : repository.findAll(spec, req.toPageable());
    }

    @Override
    public List<GameEntity> findAll() {
        log.info("Find all games");
        return repository.findAll();
    }

    @Override
    public Map<String, GameEntity> getGameMap(List<String> gameIds) {
        log.info("Get game map by ids: {}", gameIds);
        final var games = repository.findAllById(gameIds);
        return games.stream().collect(
                Collectors.toMap(
                        GameEntity::getGameId,
                        Function.identity()
                )
        );
    }
}
