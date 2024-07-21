package dev.hieplp.telegram.bot.store.impl;

import dev.hieplp.telegram.bot.entity.GameProfileEntity;
import dev.hieplp.telegram.bot.repository.GameProfileRepository;
import dev.hieplp.telegram.bot.store.GameProfileStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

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
}
