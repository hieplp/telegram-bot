package dev.hieplp.telegram.bot.service.impl;

import dev.hieplp.telegram.bot.common.exception.DuplicateException;
import dev.hieplp.telegram.bot.entity.ProfileEntity;
import dev.hieplp.telegram.bot.payload.CommonPaginationResponse;
import dev.hieplp.telegram.bot.payload.profile.CommonProfileRes;
import dev.hieplp.telegram.bot.payload.profile.CreateProfileReq;
import dev.hieplp.telegram.bot.payload.profile.GetProfilesReq;
import dev.hieplp.telegram.bot.payload.profile.UpdateProfileReq;
import dev.hieplp.telegram.bot.service.ProfileService;
import dev.hieplp.telegram.bot.store.ProfileStore;
import dev.hieplp.telegram.bot.store.ProviderStore;
import dev.hieplp.telegram.bot.store.ProxyStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private final ProfileStore profileStore;
    private final ProxyStore proxyStore;
    private final ProviderStore providerStore;

    @Override
    public CommonProfileRes create(CreateProfileReq req) {
        log.info("Create profile: {}", req);

        // Check if phone number is already in use
        if (profileStore.existsByPhoneNumber(req.phoneNumber())) {
            log.warn("Phone number {} is already in use", req.phoneNumber());
            throw new DuplicateException("Phone number is already in use");
        }

        // Find provider by providerId
        final var provider = providerStore.findById(req.providerId());

        // Find proxy by proxyId
        final var proxy = proxyStore.findById(req.proxyId());

        var entity = new ProfileEntity();
        BeanUtils.copyProperties(req, entity);
        entity.setProvider(provider);
        entity.setProxy(proxy);
        entity.setStatus(req.status());
        entity = profileStore.save(entity);

        return new CommonProfileRes(entity);
    }

    @Override
    public CommonProfileRes update(String profileId, UpdateProfileReq req) {
        return null;
    }

    @Override
    public CommonProfileRes get(String profileId) {
        return null;
    }

    @Override
    public CommonPaginationResponse<CommonProfileRes> get(GetProfilesReq req) {
        return null;
    }
}
