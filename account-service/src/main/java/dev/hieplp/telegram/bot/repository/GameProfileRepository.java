package dev.hieplp.telegram.bot.repository;

import dev.hieplp.telegram.bot.entity.GameEntity;
import dev.hieplp.telegram.bot.entity.GameProfileEntity;
import dev.hieplp.telegram.bot.entity.id.GameProfileId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface GameProfileRepository extends JpaRepository<GameProfileEntity, GameProfileId>, JpaSpecificationExecutor<GameProfileEntity> {
    List<GameProfileEntity> findAllByGame(GameEntity game);
}
