package dev.hieplp.telegram.bot.controller;

import dev.hieplp.telegram.bot.payload.CommonPaginationResponse;
import dev.hieplp.telegram.bot.payload.CommonResponse;
import dev.hieplp.telegram.bot.payload.proxy.*;
import dev.hieplp.telegram.bot.service.ProxyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/proxies")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ProxyController {

    private final ProxyService service;

    @PostMapping
    public CommonResponse<CommonProxyRes> create(@RequestBody CreateProxyReq req) {
        log.debug("Create proxy with request: {}", req);
        final var res = service.create(req);
        return CommonResponse.success(res);
    }

    @PostMapping("/bulk")
    public CommonResponse<List<CommonProxyRes>> create(@RequestBody List<CreateProxyReq> reqs) {
        log.debug("Create proxies with request: {}", reqs);
        final var res = service.create(reqs);
        return CommonResponse.success(res);
    }

    @PutMapping("/{proxyId}")
    public CommonResponse<CommonProxyRes> update(@PathVariable String proxyId,
                                                 @RequestBody UpdateProxyReq req) {
        log.debug("Update proxy with id: {} and request: {}", proxyId, req);
        final var res = service.update(proxyId, req);
        return CommonResponse.success(res);
    }

    @GetMapping("/{proxyId}")
    public CommonResponse<CommonProxyRes> findById(@PathVariable String proxyId) {
        log.debug("Get proxy with id: {}", proxyId);
        final var res = service.findById(proxyId);
        return CommonResponse.success(res);
    }

    @GetMapping
    public CommonResponse<CommonPaginationResponse<CommonProxyRes>> findAll(GetProxiesReq params) {
        log.debug("Get proxies with params: {}", params);
        final var res = service.findAll(params);
        return CommonResponse.success(res);
    }

    @PostMapping("/exists")
    public CommonResponse<List<CommonProxyRes>> exists(@RequestBody List<CommonProxyRes> proxies) {
        log.debug("Check exists proxies: {}", proxies);
        final var res = service.exists(proxies);
        return CommonResponse.success(res);
    }

    @GetMapping("/all")
    public CommonResponse<List<CommonProxyRes>> findAll() {
        log.debug("Get all proxies");
        final var res = service.findAll();
        return CommonResponse.success(res);
    }

    @GetMapping("/statistic")
    public CommonResponse<ProxyStatisticRes> getStatistic() {
        log.debug("Get proxy statistic");
        final var res = service.getStatistic();
        return CommonResponse.success(res);
    }

    @PostMapping("/replace")
    public CommonResponse<List<ReplaceProxyRes>> replace(@RequestBody List<ReplaceProxyReq> proxies) {
        log.debug("Replace proxies with request: {}", proxies);
        final var res = service.replace(proxies);
        return CommonResponse.success(res);
    }

}
