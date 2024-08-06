package dev.hieplp.telegram.bot.controller;

import dev.hieplp.telegram.bot.entity.DAutoCapacityWeekRuleEntity;
import dev.hieplp.telegram.bot.entity.DAutoCapacityWeekRuleJpo;
import dev.hieplp.telegram.bot.entity.DAutoCapacityWeekRuleJpoId;
import dev.hieplp.telegram.bot.repository.TestRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

@Service
@Transactional
@RequiredArgsConstructor
public class TestLogic {

    private final TestRepo repo;

    public void save(DAutoCapacityWeekRuleEntity entity) {
        var jpo = new DAutoCapacityWeekRuleJpo();
        BeanUtils.copyProperties(entity, jpo);
        repo.save(jpo);
    }

    public DAutoCapacityWeekRuleEntity findById(DAutoCapacityWeekRuleEntity entity) {
        var id = DAutoCapacityWeekRuleJpoId.builder()
                .companyCode(entity.getCompanyCode())
                .works(entity.getWorks())
                .hopeTappingDate(entity.getHopeTappingDate())
                .orderProductGroupCode(entity.getOrderProductGroupCode())
                .build();
        var jpo = repo.findById(id).orElseThrow(() -> new RuntimeException("Not found"));

        var entity1 = new DAutoCapacityWeekRuleEntity();
        BeanUtils.copyProperties(jpo, entity1);
        return entity1;
    }

    public void delete(DAutoCapacityWeekRuleEntity entity) {
//        var id = DAutoCapacityWeekRuleJpoId.builder()
//                .companyCode(entity.getCompanyCode())
//                .works(entity.getWorks())
//                .hopeTappingDate(entity.getHopeTappingDate())
//                .orderProductGroupCode(entity.getOrderProductGroupCode())
//                .build();
//        repo.deleteById(id);

        var jpo = new DAutoCapacityWeekRuleJpo();
        BeanUtils.copyProperties(entity, jpo);
        repo.delete(jpo);
    }
}
