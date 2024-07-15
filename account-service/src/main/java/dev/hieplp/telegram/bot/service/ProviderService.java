package dev.hieplp.telegram.bot.service;

import dev.hieplp.telegram.bot.payload.CommonPaginationResponse;
import dev.hieplp.telegram.bot.payload.provider.CommonProviderRes;
import dev.hieplp.telegram.bot.payload.provider.CreateProviderReq;
import dev.hieplp.telegram.bot.payload.provider.GetProvidersReq;
import dev.hieplp.telegram.bot.payload.provider.UpdateProviderReq;

import java.util.List;

public interface ProviderService {
    CommonProviderRes create(CreateProviderReq req);

    CommonProviderRes update(String providerId, UpdateProviderReq req);

    CommonProviderRes get(String providerId);

    CommonPaginationResponse<CommonProviderRes> get(GetProvidersReq req);

    List<CommonProviderRes> findAll();
}
