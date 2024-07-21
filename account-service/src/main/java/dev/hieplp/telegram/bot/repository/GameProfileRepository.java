package dev.hieplp.telegram.bot.repository;

import dev.hieplp.telegram.bot.entity.GameProfileEntity;
import dev.hieplp.telegram.bot.entity.id.GameProfileId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GameProfileRepository extends JpaRepository<GameProfileEntity, GameProfileId> {
}
