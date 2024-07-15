package dev.hieplp.telegram.bot.store.impl;

import dev.hieplp.telegram.bot.common.exception.NotFoundException;
import dev.hieplp.telegram.bot.entity.ProviderEntity;
import dev.hieplp.telegram.bot.payload.provider.GetProvidersReq;
import dev.hieplp.telegram.bot.repository.ProviderRepository;
import dev.hieplp.telegram.bot.store.ProviderStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.List;


@Slf4j
@Component
@RequiredArgsConstructor
public class ProviderStoreImpl implements ProviderStore {

    private final ProviderRepository repository;

    @Override
    public ProviderEntity save(ProviderEntity providerEntity) {
        log.info("Save provider entity: {}", providerEntity);
        return repository.save(providerEntity);
    }

    @Override
    public ProviderEntity findById(String providerId) {
        log.info("Find provider by id: {}", providerId);
        return repository.findById(providerId).orElseThrow(() -> {
            log.error("Provider not found by id: {}", providerId);
            return new NotFoundException("Provider not found by id: " + providerId);
        });
    }

    @Override
    public Page<ProviderEntity> get(GetProvidersReq req) {
        log.info("Get providers with request: {}", req);
        return repository.findAll(req.toPageable());
    }

    @Override
    public List<ProviderEntity> findAll() {
        log.info("Find all providers");
        return repository.findAll();
    }
}
