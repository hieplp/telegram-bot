package dev.hieplp.telegram.bot.repository;

import dev.hieplp.telegram.bot.entity.ShopEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ShopRepository extends JpaRepository<ShopEntity, String>, JpaSpecificationExecutor<ShopEntity> {
}
