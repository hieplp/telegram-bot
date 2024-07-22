package dev.hieplp.telegram.bot.repository;

import dev.hieplp.telegram.bot.entity.GameProfileEntity;
import dev.hieplp.telegram.bot.entity.id.GameProfileId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface GameProfileRepository extends JpaRepository<GameProfileEntity, GameProfileId>, JpaSpecificationExecutor<GameProfileEntity> {
}
