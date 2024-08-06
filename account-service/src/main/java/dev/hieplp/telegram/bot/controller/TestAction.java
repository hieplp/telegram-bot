package dev.hieplp.telegram.bot.controller;

import dev.hieplp.telegram.bot.entity.DAutoCapacityWeekRuleEntity;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@Transactional
@RequiredArgsConstructor
public class TestAction {

    private final TestLogic logic;

    public void save(DAutoCapacityWeekRuleEntity entity) {
        this.logic.save(entity);
    }

    public DAutoCapacityWeekRuleEntity findById(DAutoCapacityWeekRuleEntity entity) {
        return this.logic.findById(entity);
    }

    public void delete(DAutoCapacityWeekRuleEntity entity) {
        this.logic.delete(entity);
    }
}
