package dev.hieplp.telegram.bot.store.impl;

import dev.hieplp.telegram.bot.common.utils.SpecUtils;
import dev.hieplp.telegram.bot.entity.GameEntity;
import dev.hieplp.telegram.bot.entity.GameProfileEntity;
import dev.hieplp.telegram.bot.entity.id.GameProfileId;
import dev.hieplp.telegram.bot.repository.GameProfileRepository;
import dev.hieplp.telegram.bot.store.GameProfileStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class GameProfileStoreImpl implements GameProfileStore {

    private final GameProfileRepository repository;

    @Override
    public GameProfileEntity save(GameProfileEntity entity) {
        log.info("Save game profile entity: {}", entity);
        return repository.save(entity);
    }

    @Override
    public List<GameProfileEntity> saveAll(List<GameProfileEntity> entities) {
        log.info("Save all game profile entities: {}", entities);
        return repository.saveAll(entities);
    }

    @Override
    public List<GameProfileEntity> findAll(String gameId, Set<String> profileIds) {
        log.info("Get all game profile entities by profileIds: {}, gameId: {}", profileIds, gameId);
        final var where = Specification.<GameProfileEntity>where(SpecUtils.joinEqual("game", "gameId", gameId))
                .and(SpecUtils.joinIn("profile", "profileId", profileIds));
        return repository.findAll(where);
    }

    @Override
    public List<GameProfileEntity> findAllByGame(GameEntity game) {
        log.info("Get all game profile entities by game: {}", game);
        return repository.findAllByGame(game);
    }

    @Override
    public Optional<GameProfileEntity> findById(String gameId, String profileId) {
        log.info("Get game profile entity by gameId: {}, profileId: {}", gameId, profileId);
        return repository.findById(GameProfileId.builder()
                .game(gameId)
                .profile(profileId)
                .build());
    }
}
