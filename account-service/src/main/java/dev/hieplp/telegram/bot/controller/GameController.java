package dev.hieplp.telegram.bot.controller;

import dev.hieplp.telegram.bot.payload.CommonPaginationResponse;
import dev.hieplp.telegram.bot.payload.CommonResponse;
import dev.hieplp.telegram.bot.payload.game.CommonGameRes;
import dev.hieplp.telegram.bot.payload.game.CreateGameReq;
import dev.hieplp.telegram.bot.payload.game.GetGamesReq;
import dev.hieplp.telegram.bot.payload.game.UpdateGameReq;
import dev.hieplp.telegram.bot.service.GameService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/games")
@CrossOrigin(origins = "*", maxAge = 3600)
public class GameController {

    private final GameService service;

    private final TestFlow flow;

    @GetMapping("/test")
    public void test() {
        this.flow.test();
    }

    @GetMapping("/test2")
    public void test2() {
        this.flow.test1();
    }

    @GetMapping("/test3")
    public void test3() {
        this.flow.test2();
    }

    @GetMapping("/delete")
    public void delete() {
        this.flow.delete();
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
