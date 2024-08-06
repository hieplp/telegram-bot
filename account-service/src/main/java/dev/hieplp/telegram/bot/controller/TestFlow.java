package dev.hieplp.telegram.bot.controller;

import dev.hieplp.telegram.bot.entity.DAutoCapacityWeekRuleEntity;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class TestFlow {

    private final TestAction action;

    public void test() {
        System.out.println("TestFlow.test");
        var now = ZonedDateTime.now()
                .toLocalDate()
                .atStartOfDay(ZoneOffset.UTC);

        var fEntity = new DAutoCapacityWeekRuleEntity();
        fEntity.setWorks("1");
        fEntity.setCompanyCode("1");
        fEntity.setHopeTappingDate(now);
        fEntity.setOrderProductGroupCode("1");

        var entity = action.findById(fEntity);

        var tomorrow = now.plusDays(1);
        entity.setHopeTappingDate(tomorrow);
        entity.setActiveFlag(UUID.randomUUID().toString());

        action.save(entity);

    }

    public void test1() {
        System.out.println("TestFlow.test1");

        var now = ZonedDateTime.now()
                .toLocalDate()
                .atStartOfDay(ZoneOffset.UTC);

        var fEntity = new DAutoCapacityWeekRuleEntity();
        fEntity.setWorks("1");
        fEntity.setCompanyCode("1");
        fEntity.setHopeTappingDate(now);
        fEntity.setOrderProductGroupCode("1");
        fEntity.setActiveFlag("N");

        action.save(fEntity);
    }

    public void test2() {
        System.out.println("TestFlow.test2");

        var now = ZonedDateTime.now()
                .toLocalDate()
                .atStartOfDay(ZoneOffset.UTC);

        var fEntity = new DAutoCapacityWeekRuleEntity();
        fEntity.setWorks("1");
        fEntity.setCompanyCode("1");
        fEntity.setHopeTappingDate(now);
        fEntity.setOrderProductGroupCode("1");
        fEntity.setActiveFlag(UUID.randomUUID().toString());

        action.save(fEntity);
    }

    public void delete() {
        System.out.println("TestFlow.delete");

        var now = ZonedDateTime.now()
                .plusDays(1)
                .toLocalDate()
                .atStartOfDay(ZoneOffset.UTC);

        var fEntity = new DAutoCapacityWeekRuleEntity();
        fEntity.setWorks("1");
        fEntity.setCompanyCode("1");
        fEntity.setHopeTappingDate(now);
        fEntity.setOrderProductGroupCode("1");

        action.delete(fEntity);
    }
}
