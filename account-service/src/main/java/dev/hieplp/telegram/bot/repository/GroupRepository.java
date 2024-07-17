package dev.hieplp.telegram.bot.repository;

import dev.hieplp.telegram.bot.entity.GroupEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GroupRepository extends JpaRepository<GroupEntity, String> {
}
