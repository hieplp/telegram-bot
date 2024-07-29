package dev.hieplp.telegram.bot.service.impl;

import dev.hieplp.telegram.bot.common.enums.profile.ProfileStatus;
import dev.hieplp.telegram.bot.common.exception.DuplicateException;
import dev.hieplp.telegram.bot.common.utils.ObjUtils;
import dev.hieplp.telegram.bot.entity.GroupEntity;
import dev.hieplp.telegram.bot.entity.ProfileEntity;
import dev.hieplp.telegram.bot.entity.ProxyEntity;
import dev.hieplp.telegram.bot.entity.ShopEntity;
import dev.hieplp.telegram.bot.payload.CommonPaginationResponse;
import dev.hieplp.telegram.bot.payload.profile.CommonProfileRes;
import dev.hieplp.telegram.bot.payload.profile.CreateProfileReq;
import dev.hieplp.telegram.bot.payload.profile.GetProfilesReq;
import dev.hieplp.telegram.bot.payload.profile.UpdateProfileReq;
import dev.hieplp.telegram.bot.service.ProfileService;
import dev.hieplp.telegram.bot.store.GroupStore;
import dev.hieplp.telegram.bot.store.ProfileStore;
import dev.hieplp.telegram.bot.store.ProxyStore;
import dev.hieplp.telegram.bot.store.ShopStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private final ProfileStore profileStore;
    private final GroupStore groupStore;
    private final ProxyStore proxyStore;
    private final ShopStore shopStore;

    @Override
    public CommonProfileRes create(CreateProfileReq req) {
        log.info("Create profile: {}", req);

        validatePhoneNumber(req.phoneNumber());

        var entity = new ProfileEntity();
        BeanUtils.copyProperties(req, entity);

        if (!ObjectUtils.isEmpty(req.groupId())) {
            final var group = groupStore.findById(req.groupId());
            entity.setGroup(group);
        }

        if (!ObjectUtils.isEmpty(req.shopId())) {
            final var shop = shopStore.findById(req.shopId());
            entity.setShop(shop);
        }

        if (!ObjectUtils.isEmpty(req.proxyId())) {
            final var proxy = proxyStore.findById(req.proxyId());
            entity.setProxy(proxy);
        }

        entity.setStatus(ProfileStatus.ACTIVE);
        entity = profileStore.save(entity);
        log.debug("Profile created: {}", entity);

        return new CommonProfileRes(entity);
    }

    @Override
    public List<CommonProfileRes> create(List<CreateProfileReq> reqs) {
        log.info("Create profiles: {}", reqs);

        // Get all groups
        var groupIds = reqs.stream()
                .map(CreateProfileReq::groupId)
                .toList();
        var groupMap = groupStore.findAllById(groupIds).stream()
                .collect(Collectors.toMap(GroupEntity::getGroupId, Function.identity()));

        // Get all shops
        var shopIds = reqs.stream()
                .map(CreateProfileReq::shopId)
                .toList();
        var shopMap = shopStore.findAllById(shopIds).stream()
                .collect(Collectors.toMap(ShopEntity::getShopId, Function.identity()));

        // Get all proxies
        var proxyIds = reqs.stream()
                .map(CreateProfileReq::proxyId)
                .toList();
        var proxyMap = proxyStore.findAllById(proxyIds).stream()
                .collect(Collectors.toMap(ProxyEntity::getProxyId, Function.identity()));

        var entities = reqs.stream()
                .map(req -> {
                    validatePhoneNumber(req.phoneNumber());

                    var entity = new ProfileEntity();
                    BeanUtils.copyProperties(req, entity);

                    if (groupMap.containsKey(req.groupId())) {
                        entity.setGroup(groupMap.get(req.groupId()));
                    }

                    if (shopMap.containsKey(req.shopId())) {
                        entity.setShop(shopMap.get(req.shopId()));
                    }

                    if (proxyMap.containsKey(req.proxyId())) {
                        entity.setProxy(proxyMap.get(req.proxyId()));
                    }

                    entity.setStatus(ProfileStatus.ACTIVE);
                    return entity;
                })
                .toList();
        entities = profileStore.saveAll(entities);
        log.debug("Profiles created: {}", entities);

        return CommonProfileRes.from(entities);
    }

    @Override
    public CommonProfileRes update(String profileId, UpdateProfileReq req) {
        log.info("Update profile: {}", req);

        var profile = profileStore.findById(profileId);

        var isUpdated = false;

        if (!ObjectUtils.nullSafeEquals(req.phoneNumber(), profile.getPhoneNumber())) {
            profile.setPhoneNumber(req.phoneNumber());
            isUpdated = true;
        }

        if (!ObjectUtils.nullSafeEquals(req.description(), profile.getDescription())) {
            profile.setDescription(req.description());
            isUpdated = true;
        }

        if (ObjUtils.isProxyChanged(req.proxyId(), profile.getProxy())) {
            final var proxy = proxyStore.findById(req.proxyId());
            profile.setProxy(proxy);
            isUpdated = true;
        }

        if (ObjUtils.isGroupChanged(req.groupId(), profile.getGroup())) {
            final var group = groupStore.findById(req.groupId());
            profile.setGroup(group);
            isUpdated = true;
        }

        if (ObjUtils.isShopChanged(req.shopId(), profile.getShop())) {
            final var shop = shopStore.findById(req.shopId());
            profile.setShop(shop);
            isUpdated = true;
        }

        if (!ObjectUtils.nullSafeEquals(req.status(), profile.getStatus())) {
            profile.setStatus(req.status());
            isUpdated = true;
        }

        if (!ObjectUtils.nullSafeEquals(req.type(), profile.getType())) {
            profile.setType(req.type());
            isUpdated = true;
        }

        if (!ObjectUtils.nullSafeEquals(req.location(), profile.getLocation())) {
            profile.setLocation(req.location());
            isUpdated = true;
        }

        if (!ObjectUtils.nullSafeEquals(req.fa2Code(), profile.getFa2Code())) {
            profile.setFa2Code(req.fa2Code());
            isUpdated = true;
        }

        if (isUpdated) {
            profile = profileStore.save(profile);
            log.debug("Profile updated: {}", profile);
        }

        return new CommonProfileRes(profile);
    }

    @Override
    public CommonProfileRes get(String profileId) {
        log.info("Get profile: {}", profileId);
        final var entity = profileStore.findById(profileId);
        return new CommonProfileRes(entity);
    }

    @Override
    public CommonPaginationResponse<CommonProfileRes> findAll(GetProfilesReq req) {
        log.info("Get profiles: {}", req);
        final var page = profileStore.findAll(req);
        return new CommonPaginationResponse<>(page, CommonProfileRes.from(page.getContent()));
    }

    @Override
    public List<CommonProfileRes> findAll() {
        log.info("Find all profiles");
        final var entities = profileStore.findAll();
        return CommonProfileRes.from(entities);
    }

    private void validatePhoneNumber(String phoneNumber) {
        if (profileStore.existsByPhoneNumber(phoneNumber)) {
            log.warn("Phone number {} is already in use", phoneNumber);
            throw new DuplicateException("Phone number is already in use");
        }
    }
}
