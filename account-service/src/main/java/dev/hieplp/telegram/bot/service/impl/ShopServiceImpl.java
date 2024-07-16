package dev.hieplp.telegram.bot.service.impl;

import dev.hieplp.telegram.bot.common.enums.shop.ShopStatus;
import dev.hieplp.telegram.bot.entity.ShopEntity;
import dev.hieplp.telegram.bot.payload.CommonPaginationResponse;
import dev.hieplp.telegram.bot.payload.shop.CommonShopRes;
import dev.hieplp.telegram.bot.payload.shop.CreateShopReq;
import dev.hieplp.telegram.bot.payload.shop.GetShopsReq;
import dev.hieplp.telegram.bot.payload.shop.UpdateShopReq;
import dev.hieplp.telegram.bot.service.ShopService;
import dev.hieplp.telegram.bot.store.ProviderStore;
import dev.hieplp.telegram.bot.store.ShopStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShopServiceImpl implements ShopService {

    private final ShopStore shopStore;
    private final ProviderStore providerStore;

    @Override
    public CommonShopRes create(CreateShopReq req) {
        log.info("Create shop with request: {}", req);

        // Create shop entity
        var entity = new ShopEntity();
        BeanUtils.copyProperties(req, entity);
        entity.setStatus(ShopStatus.ACTIVE);

        // Set provider
        final var provider = providerStore.findById(req.providerId());
        entity.setProvider(provider);

        // Save shop entity
        entity = shopStore.save(entity);
        log.debug("Shop created: {}", entity);

        return new CommonShopRes(entity);
    }

    @Override
    public CommonShopRes update(String shopId, UpdateShopReq req) {
        log.info("Update shop with id: {} and request: {}", shopId, req);

        final var entity = shopStore.findById(shopId);

        var isUpdated = false;

        if (!ObjectUtils.nullSafeEquals(entity.getName(), req.name())) {
            entity.setName(req.name());
            isUpdated = true;
        }

        if (!ObjectUtils.nullSafeEquals(entity.getDescription(), req.description())) {
            entity.setDescription(req.description());
            isUpdated = true;
        }

        if (!ObjectUtils.nullSafeEquals(entity.getLink(), req.link())) {
            entity.setLink(req.link());
            isUpdated = true;
        }

        if (!ObjectUtils.nullSafeEquals(entity.getStatus(), req.status())) {
            entity.setStatus(req.status());
            isUpdated = true;
        }

        if (!ObjectUtils.nullSafeEquals(entity.getProvider().getProviderId(), req.providerId())) {
            final var provider = providerStore.findById(req.providerId());
            entity.setProvider(provider);
            isUpdated = true;
        }

        if (isUpdated) {
            shopStore.save(entity);
            log.debug("Shop updated: {}", entity);
        }

        return new CommonShopRes(entity);
    }

    @Override
    public CommonShopRes get(String shopId) {
        log.info("Get shop with id: {}", shopId);
        final var entity = shopStore.findById(shopId);
        return new CommonShopRes(entity);
    }

    @Override
    public CommonPaginationResponse<CommonShopRes> getList(GetShopsReq req) {
        log.info("Get list of shops with request: {}", req);
        final var page = shopStore.getList(req);
        return new CommonPaginationResponse<>(page, CommonShopRes.from(page.getContent()));
    }

    @Override
    public List<CommonShopRes> findAll() {
        log.info("Find all shops");
        final var entities = shopStore.findAll();
        return CommonShopRes.from(entities);
    }
}