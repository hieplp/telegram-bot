package dev.hieplp.telegram.bot.repository;

import dev.hieplp.telegram.bot.entity.GameEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface GameRepository extends JpaRepository<GameEntity, String>, JpaSpecificationExecutor<GameEntity> {
}
