package dev.hieplp.telegram.bot.controller;

import dev.hieplp.telegram.bot.payload.CommonPaginationResponse;
import dev.hieplp.telegram.bot.payload.CommonResponse;
import dev.hieplp.telegram.bot.payload.profile.CommonProfileRes;
import dev.hieplp.telegram.bot.payload.profile.CreateProfileReq;
import dev.hieplp.telegram.bot.payload.profile.GetProfilesReq;
import dev.hieplp.telegram.bot.payload.profile.UpdateProfileReq;
import dev.hieplp.telegram.bot.service.ProfileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/profiles")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ProfileController {

    private final ProfileService service;

    @PostMapping
    public CommonResponse<CommonProfileRes> create(@RequestBody CreateProfileReq req) {
        log.debug("Create profile: {}", req);
        final var res = service.create(req);
        return CommonResponse.success(res);
    }

    @PostMapping("/bulk")
    public CommonResponse<List<CommonProfileRes>> create(@RequestBody List<CreateProfileReq> reqs) {
        log.debug("Create profiles: {}", reqs);
        final var res = service.create(reqs);
        return CommonResponse.success(res);
    }

    @PutMapping("/{profileId}")
    public CommonResponse<CommonProfileRes> update(@PathVariable String profileId, @RequestBody UpdateProfileReq req) {
        log.debug("Update profile: {}", req);
        final var res = service.update(profileId, req);
        return CommonResponse.success(res);
    }

    @GetMapping
    public CommonResponse<CommonPaginationResponse<CommonProfileRes>> get(GetProfilesReq req) {
        log.debug("Get profiles: {}", req);
        final var res = service.findAll(req);
        return CommonResponse.success(res);
    }

    @GetMapping("/{profileId}")
    public CommonResponse<CommonProfileRes> get(@PathVariable String profileId) {
        log.debug("Get profile: {}", profileId);
        final var res = service.get(profileId);
        return CommonResponse.success(res);
    }

    @GetMapping("/all")
    public CommonResponse<List<CommonProfileRes>> findAll() {
        log.debug("Get all profiles");
        final var res = service.findAll();
        return CommonResponse.success(res);
    }

}
