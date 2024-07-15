package dev.hieplp.telegram.bot.service.impl;

import dev.hieplp.telegram.bot.common.enums.provider.ProviderStatus;
import dev.hieplp.telegram.bot.entity.ProviderEntity;
import dev.hieplp.telegram.bot.payload.CommonPaginationResponse;
import dev.hieplp.telegram.bot.payload.provider.CommonProviderRes;
import dev.hieplp.telegram.bot.payload.provider.CreateProviderReq;
import dev.hieplp.telegram.bot.payload.provider.GetProvidersReq;
import dev.hieplp.telegram.bot.payload.provider.UpdateProviderReq;
import dev.hieplp.telegram.bot.service.ProviderService;
import dev.hieplp.telegram.bot.store.ProviderStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProviderServiceImpl implements ProviderService {

    private final ProviderStore providerStore;

    @Override
    public CommonProviderRes create(CreateProviderReq req) {
        log.info("Create provider with request: {}", req);

        var entity = new ProviderEntity();
        BeanUtils.copyProperties(req, entity);
        entity.setStatus(ProviderStatus.ACTIVE);
        entity = providerStore.save(entity);
        log.debug("Provider created: {}", entity);

        return new CommonProviderRes(entity);
    }

    @Override
    public CommonProviderRes update(String providerId, UpdateProviderReq req) {
        log.info("Update provider with id: {} and request: {}", providerId, req);

        var entity = providerStore.findById(providerId);

        var isUpdated = false;

        if (!ObjectUtils.nullSafeEquals(entity.getName(), req.name())) {
            entity.setName(req.name());
            isUpdated = true;
        }

        if (!ObjectUtils.nullSafeEquals(entity.getLink(), req.link())) {
            entity.setLink(req.link());
            isUpdated = true;
        }

        if (!ObjectUtils.nullSafeEquals(entity.getDescription(), req.description())) {
            entity.setDescription(req.description());
            isUpdated = true;
        }

        if (!ObjectUtils.nullSafeEquals(entity.getType(), req.type())) {
            entity.setType(req.type());
            isUpdated = true;
        }

        if (!ObjectUtils.nullSafeEquals(entity.getStatus(), req.status())) {
            entity.setStatus(req.status());
            isUpdated = true;
        }

        if (isUpdated) {
            entity = providerStore.save(entity);
            log.debug("Provider updated: {}", entity);
        }

        return new CommonProviderRes(entity);
    }

    @Override
    public CommonProviderRes get(String providerId) {
        log.info("Get provider by id: {}", providerId);
        final var entity = providerStore.findById(providerId);
        return new CommonProviderRes(entity);
    }

    @Override
    public CommonPaginationResponse<CommonProviderRes> get(GetProvidersReq req) {
        log.info("Get providers with request: {}", req);
        final var page = providerStore.get(req);
        return new CommonPaginationResponse<>(page, CommonProviderRes.from(page.getContent()));
    }

    @Override
    public List<CommonProviderRes> findAll() {
        log.info("Find all providers");
        final var entities = providerStore.findAll();
        return CommonProviderRes.from(entities);
    }
}
