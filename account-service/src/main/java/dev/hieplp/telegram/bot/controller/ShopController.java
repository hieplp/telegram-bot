package dev.hieplp.telegram.bot.controller;

import dev.hieplp.telegram.bot.payload.CommonPaginationResponse;
import dev.hieplp.telegram.bot.payload.CommonResponse;
import dev.hieplp.telegram.bot.payload.shop.CommonShopRes;
import dev.hieplp.telegram.bot.payload.shop.CreateShopReq;
import dev.hieplp.telegram.bot.payload.shop.GetShopsReq;
import dev.hieplp.telegram.bot.payload.shop.UpdateShopReq;
import dev.hieplp.telegram.bot.service.ShopService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/shops")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ShopController {

    private final ShopService service;

    @PostMapping
    public CommonResponse<CommonShopRes> create(@RequestBody CreateShopReq req) {
        log.debug("Create shop with request: {}", req);
        final var res = service.create(req);
        return CommonResponse.success(res);
    }

    @PutMapping("/{shopId}")
    public CommonResponse<CommonShopRes> update(@PathVariable String shopId,
                                                @RequestBody UpdateShopReq req) {
        log.debug("Update shop with id: {} and request: {}", shopId, req);
        final var res = service.update(shopId, req);
        return CommonResponse.success(res);
    }

    @GetMapping("/{shopId}")
    public CommonResponse<CommonShopRes> get(@PathVariable String shopId) {
        log.debug("Get shop with id: {}", shopId);
        final var res = service.get(shopId);
        return CommonResponse.success(res);
    }

    @GetMapping
    public CommonResponse<CommonPaginationResponse<CommonShopRes>> getList(GetShopsReq req) {
        log.debug("Get list of shops with request: {}", req);
        final var res = service.getList(req);
        return CommonResponse.success(res);
    }

    @GetMapping("/all")
    public CommonResponse<List<CommonShopRes>> findAll() {
        log.debug("Get all shops");
        final var res = service.findAll();
        return CommonResponse.success(res);
    }
}
