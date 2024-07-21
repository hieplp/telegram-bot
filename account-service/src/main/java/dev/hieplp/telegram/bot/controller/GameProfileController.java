package dev.hieplp.telegram.bot.controller;

import dev.hieplp.telegram.bot.payload.CommonResponse;
import dev.hieplp.telegram.bot.payload.gameprofile.CommonGameProfileRes;
import dev.hieplp.telegram.bot.payload.gameprofile.SaveGameProfileReq;
import dev.hieplp.telegram.bot.service.GameProfileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/game-profiles")
@CrossOrigin(origins = "*", maxAge = 3600)
public class GameProfileController {

    private final GameProfileService service;

    @PostMapping
    public CommonResponse<CommonGameProfileRes> save(@RequestBody SaveGameProfileReq req) {
        log.info("Save game profile request: {}", req);
        final var res = service.save(req);
        return CommonResponse.success(res);
    }

    @PostMapping("/all")
    public CommonResponse<List<CommonGameProfileRes>> saveAll(@RequestBody List<SaveGameProfileReq> reqs) {
        log.info("Save all game profile request: {}", reqs);
        final var res = service.saveAll(reqs);
        return CommonResponse.success(res);
    }

}
