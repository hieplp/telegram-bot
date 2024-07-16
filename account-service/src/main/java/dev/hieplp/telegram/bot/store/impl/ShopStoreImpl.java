package dev.hieplp.telegram.bot.store.impl;

import dev.hieplp.telegram.bot.common.exception.NotFoundException;
import dev.hieplp.telegram.bot.entity.ShopEntity;
import dev.hieplp.telegram.bot.payload.shop.GetShopsReq;
import dev.hieplp.telegram.bot.repository.ShopRepository;
import dev.hieplp.telegram.bot.store.ShopStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ShopStoreImpl implements ShopStore {

    private final ShopRepository repository;

    @Override
    public ShopEntity save(ShopEntity entity) {
        log.info("Save shop entity: {}", entity);
        return repository.save(entity);
    }

    @Override
    public ShopEntity findById(String shopId) {
        log.info("Get shop entity by shopId: {}", shopId);
        return repository.findById(shopId)
                .orElseThrow(() -> {
                    log.warn("Shop entity not found by shopId: {}", shopId);
                    return new NotFoundException("Shop entity not found by shopId: " + shopId);
                });
    }

    @Override
    public Page<ShopEntity> getList(GetShopsReq req) {
        log.info("Get list of shop entities with request: {}", req);
        return repository.findAll(req.toPageable());
    }

    @Override
    public List<ShopEntity> findAll() {
        log.info("Get all shop entities");
        return repository.findAll();
    }

    @Override
    public List<ShopEntity> findAllById(List<String> ids) {
        log.info("Get all shop entities by ids: {}", ids);
        return repository.findAllById(ids);
    }
}
