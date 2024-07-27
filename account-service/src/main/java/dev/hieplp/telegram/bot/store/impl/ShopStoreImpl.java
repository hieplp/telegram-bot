package dev.hieplp.telegram.bot.store.impl;

import dev.hieplp.telegram.bot.common.exception.NotFoundException;
import dev.hieplp.telegram.bot.common.utils.SpecUtils;
import dev.hieplp.telegram.bot.entity.ShopEntity;
import dev.hieplp.telegram.bot.payload.shop.GetShopsReq;
import dev.hieplp.telegram.bot.repository.ShopRepository;
import dev.hieplp.telegram.bot.store.ShopStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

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

        final var where = new LinkedList<Specification<ShopEntity>>();

        if (Objects.nonNull(req.getProviderId())) {
            where.add(SpecUtils.joinEqual("provider", "providerId", req.getProviderId()));
        }

        final var spec = SpecUtils.where(where);
        return Objects.isNull(spec)
                ? repository.findAll(req.toPageable())
                : repository.findAll(spec, req.toPageable());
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
