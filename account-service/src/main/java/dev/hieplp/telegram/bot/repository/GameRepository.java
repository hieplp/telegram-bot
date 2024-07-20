package dev.hieplp.telegram.bot.repository;

import dev.hieplp.telegram.bot.entity.GameEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GameRepository extends JpaRepository<GameEntity, String> {
}
