package dev.hieplp.telegram.bot.controller;

import dev.hieplp.telegram.bot.payload.CommonPaginationResponse;
import dev.hieplp.telegram.bot.payload.CommonResponse;
import dev.hieplp.telegram.bot.payload.gameprofile.CommonGameProfileRes;
import dev.hieplp.telegram.bot.payload.gameprofile.GameProfileStatisticRes;
import dev.hieplp.telegram.bot.payload.gameprofile.GetGameProfilesReq;
import dev.hieplp.telegram.bot.payload.gameprofile.SaveGameProfileReq;
import dev.hieplp.telegram.bot.service.GameProfileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/games/{gameId}/profiles")
@CrossOrigin(origins = "*", maxAge = 3600)
public class GameProfileController {

    private final GameProfileService service;

    @PostMapping
    public CommonResponse<CommonGameProfileRes> save(@PathVariable String gameId,
                                                     @RequestBody SaveGameProfileReq req) {
        log.info("Save profile for game: {} with request: {}", gameId, req);
        final var res = service.save(gameId, req);
        return CommonResponse.success(res);
    }

    @PostMapping("/all")
    public CommonResponse<List<CommonGameProfileRes>> saveAll(@PathVariable String gameId,
                                                              @RequestBody List<SaveGameProfileReq> reqs) {
        log.info("Save all profiles for game: {} with request: {}", gameId, reqs);
        final var res = service.saveAll(gameId, reqs);
        return CommonResponse.success(res);
    }

    @GetMapping
    public CommonResponse<CommonPaginationResponse<CommonGameProfileRes>> findAll(@PathVariable String gameId,
                                                                                  GetGameProfilesReq req) {
        log.info("Find all profiles for game: {} with request: {}", gameId, req);
        final var res = service.findAll(gameId, req);
        return CommonResponse.success(res);
    }

    @GetMapping("/config")
    public CommonResponse<Map<String, Object>> getAllProfilesConfig(@PathVariable String gameId) {
        log.info("Get all profiles config for game: {}", gameId);
        final var res = service.getAllProfilesConfig(gameId);
        return CommonResponse.success(res);
    }

    @GetMapping("/statistics")
    public CommonResponse<GameProfileStatisticRes> getStatistics(@PathVariable String gameId) {
        log.info("Get statistic for game: {}", gameId);
        final var res = service.getStatistics(gameId);
        return CommonResponse.success(res);
    }

    @GetMapping("/{profileId}/telegram-data")
    public CommonResponse<CommonGameProfileRes> saveTData(@PathVariable String gameId, @PathVariable String profileId) {
        log.info("Save telegram data for game: {} and profile: {}", gameId, profileId);
        final var res = service.saveTData(gameId, profileId);
        return CommonResponse.success(res);
    }

}
