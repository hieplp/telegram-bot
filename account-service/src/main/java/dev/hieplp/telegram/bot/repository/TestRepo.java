package dev.hieplp.telegram.bot.repository;

import dev.hieplp.telegram.bot.entity.DAutoCapacityWeekRuleJpo;
import dev.hieplp.telegram.bot.entity.DAutoCapacityWeekRuleJpoId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TestRepo extends JpaRepository<DAutoCapacityWeekRuleJpo, DAutoCapacityWeekRuleJpoId> {
}
