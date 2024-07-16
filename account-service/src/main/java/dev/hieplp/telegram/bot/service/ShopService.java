package dev.hieplp.telegram.bot.service;

import dev.hieplp.telegram.bot.payload.CommonPaginationResponse;
import dev.hieplp.telegram.bot.payload.shop.CommonShopRes;
import dev.hieplp.telegram.bot.payload.shop.CreateShopReq;
import dev.hieplp.telegram.bot.payload.shop.GetShopsReq;
import dev.hieplp.telegram.bot.payload.shop.UpdateShopReq;

import java.util.List;

public interface ShopService {
    CommonShopRes create(CreateShopReq req);

    CommonShopRes update(String shopId, UpdateShopReq req);

    CommonShopRes get(String shopId);

    CommonPaginationResponse<CommonShopRes> getList(GetShopsReq req);

    List<CommonShopRes> findAll();
}
