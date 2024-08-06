package dev.hieplp.telegram.bot.controller;

import dev.hieplp.telegram.bot.entity.DAutoCapacityWeekRuleEntity;
import dev.hieplp.telegram.bot.entity.DAutoCapacityWeekRuleJpo;
import dev.hieplp.telegram.bot.entity.DAutoCapacityWeekRuleJpoId;
import dev.hieplp.telegram.bot.payload.CommonPaginationResponse;
import dev.hieplp.telegram.bot.payload.CommonResponse;
import dev.hieplp.telegram.bot.payload.game.CommonGameRes;
import dev.hieplp.telegram.bot.payload.game.CreateGameReq;
import dev.hieplp.telegram.bot.payload.game.GetGamesReq;
import dev.hieplp.telegram.bot.payload.game.UpdateGameReq;
import dev.hieplp.telegram.bot.repository.TestRepo;
import dev.hieplp.telegram.bot.service.GameService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/games")
@CrossOrigin(origins = "*", maxAge = 3600)
public class GameController {

    private final GameService service;

    private final TestRepo testRepo;

    @GetMapping("/test")
    public void test() {
        var now = ZonedDateTime.now()
                .toLocalDate()
                .atStartOfDay(ZoneId.systemDefault());

        var t = testRepo.findById(DAutoCapacityWeekRuleJpoId.builder()
                .works("1")
                .companyCode("1")
                .hopeTappingDate(now)
                .orderProductGroupCode("1")
                .build()).orElseThrow(() -> new RuntimeException("Not found"));
        var entity = new DAutoCapacityWeekRuleEntity();
        BeanUtils.copyProperties(t, entity);

        entity.setActiveFlag(UUID.randomUUID().toString());

        var saveJpo = new DAutoCapacityWeekRuleJpo();
        BeanUtils.copyProperties(entity, saveJpo);

        testRepo.save(saveJpo);
//        testRepo.save(TestEntity.builder()
//                .id(now)
//                .build());
    }

    @GetMapping("/test2")
    public void test2() {
        var t = new DAutoCapacityWeekRuleJpo();
        t.setCompanyCode("1");
        t.setHopeTappingDate(ZonedDateTime.now().toLocalDate().atStartOfDay(ZoneId.systemDefault()));
        t.setOrderProductGroupCode("1");
        t.setWorks("1");
        t.setActiveFlag("N");
        testRepo.save(t);
    }

    @PostMapping
    public CommonResponse<CommonGameRes> create(@RequestBody CreateGameReq req) {
        log.debug("Create game with request: {}", req);
        final var res = service.create(req);
        return CommonResponse.success(res);
    }

    @PutMapping("/{gameId}")
    public CommonResponse<CommonGameRes> update(@PathVariable String gameId,
                                                @RequestBody UpdateGameReq req) {
        log.debug("Update game with gameId: {} and request: {}", gameId, req);
        final var res = service.update(gameId, req);
        return CommonResponse.success(res);
    }

    @GetMapping("/{gameId}")
    public CommonResponse<CommonGameRes> findById(@PathVariable String gameId) {
        log.debug("Find game by id: {}", gameId);
        final var res = service.findById(gameId);
        return CommonResponse.success(res);
    }

    @GetMapping
    public CommonResponse<CommonPaginationResponse<CommonGameRes>> findAll(GetGamesReq req) {
        log.debug("Find all games with request: {}", req);
        final var res = service.findAll(req);
        return CommonResponse.success(res);
    }

    @GetMapping("/all")
    public CommonResponse<List<CommonGameRes>> findAll() {
        log.debug("Find all games");
        final var res = service.findAll();
        return CommonResponse.success(res);
    }

}
