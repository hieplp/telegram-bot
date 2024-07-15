package dev.hieplp.telegram.bot.store;

import dev.hieplp.telegram.bot.entity.ProviderEntity;
import dev.hieplp.telegram.bot.payload.provider.GetProvidersReq;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ProviderStore {
    ProviderEntity save(ProviderEntity providerEntity);

    ProviderEntity findById(String providerId);

    Page<ProviderEntity> get(GetProvidersReq req);

    List<ProviderEntity> findAll();
}
