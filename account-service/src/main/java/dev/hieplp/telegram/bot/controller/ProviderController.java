package dev.hieplp.telegram.bot.controller;

import dev.hieplp.telegram.bot.payload.CommonPaginationResponse;
import dev.hieplp.telegram.bot.payload.CommonResponse;
import dev.hieplp.telegram.bot.payload.provider.CommonProviderRes;
import dev.hieplp.telegram.bot.payload.provider.CreateProviderReq;
import dev.hieplp.telegram.bot.payload.provider.GetProvidersReq;
import dev.hieplp.telegram.bot.payload.provider.UpdateProviderReq;
import dev.hieplp.telegram.bot.service.ProviderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/providers")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ProviderController {

    private final ProviderService service;

    @PostMapping
    public CommonResponse<CommonProviderRes> create(@RequestBody CreateProviderReq req) {
        log.debug("Create provider with request: {}", req);
        final var res = service.create(req);
        return CommonResponse.success(res);
    }

    @PutMapping("/{providerId}")
    public CommonResponse<CommonProviderRes> update(@PathVariable String providerId,
                                                    @RequestBody UpdateProviderReq req) {
        log.debug("Update provider with id: {} and request: {}", providerId, req);
        final var res = service.update(providerId, req);
        return CommonResponse.success(res);
    }

    @GetMapping("/{providerId}")
    public CommonResponse<CommonProviderRes> get(@PathVariable String providerId) {
        log.debug("Get provider with id: {}", providerId);
        final var res = service.get(providerId);
        return CommonResponse.success(res);
    }

    @GetMapping
    public CommonResponse<CommonPaginationResponse<CommonProviderRes>> get(GetProvidersReq params) {
        log.debug("Get providers with request: {}", params);
        final var res = service.get(params);
        return CommonResponse.success(res);
    }

    @GetMapping("/all")
    public CommonResponse<List<CommonProviderRes>> getAll() {
        log.info("Get all providers");
        final var res = service.findAll();
        return CommonResponse.success(res);
    }
}
