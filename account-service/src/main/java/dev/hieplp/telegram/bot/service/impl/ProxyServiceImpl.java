package dev.hieplp.telegram.bot.service.impl;

import dev.hieplp.telegram.bot.common.enums.proxy.ProxyStatus;
import dev.hieplp.telegram.bot.common.validator.ProxyValidator;
import dev.hieplp.telegram.bot.entity.ProxyEntity;
import dev.hieplp.telegram.bot.entity.ShopEntity;
import dev.hieplp.telegram.bot.payload.CommonPaginationResponse;
import dev.hieplp.telegram.bot.payload.proxy.*;
import dev.hieplp.telegram.bot.service.ProxyService;
import dev.hieplp.telegram.bot.store.ProxyStore;
import dev.hieplp.telegram.bot.store.ShopStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.sql.Timestamp;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProxyServiceImpl implements ProxyService {

    private final ProxyStore proxyStore;
    private final ShopStore shopStore;

    @Override
    public CommonProxyRes create(CreateProxyReq req) {
        log.info("Create proxy with request: {}", req);

        ProxyValidator.checkHost(req.host());
        ProxyValidator.checkPort(req.port());

        var entity = new ProxyEntity();
        BeanUtils.copyProperties(req, entity);
        entity.setStatus(ProxyStatus.ACTIVE);

        final var shop = shopStore.findById(req.shopId());
        entity.setShop(shop);

        entity = proxyStore.save(entity);
        log.debug("Proxy created: {}", entity);

        return new CommonProxyRes(entity);
    }

    @Override
    public List<CommonProxyRes> create(List<CreateProxyReq> reqs) {
        log.info("Create proxies with request: {}", reqs);

        // Get all shop ids
        var shopIds = reqs.stream()
                .map(CreateProxyReq::shopId)
                .toList();
        var shopMap = shopStore.findAllById(shopIds).stream()
                .collect(Collectors.toMap(ShopEntity::getShopId, Function.identity()));

        var entities = reqs.stream()
                .map(req -> {

                    ProxyValidator.checkHost(req.host());
                    ProxyValidator.checkPort(req.port());

                    var entity = new ProxyEntity();
                    BeanUtils.copyProperties(req, entity);
                    entity.setStatus(ProxyStatus.ACTIVE);

                    if (shopMap.containsKey(req.shopId())) {
                        entity.setShop(shopMap.get(req.shopId()));
                    }

                    return entity;
                })
                .toList();
        entities = proxyStore.saveAll(entities);
        log.debug("Proxies created: {}", entities);

        return CommonProxyRes.from(entities);
    }

    @Override
    public CommonProxyRes update(String proxyId, UpdateProxyReq req) {
        log.info("Update proxy with id: {} and request: {}", proxyId, req);

        var entity = proxyStore.findById(proxyId);

        var isUpdated = false;

        if (!ObjectUtils.nullSafeEquals(req.host(), entity.getHost())) {
            log.debug("Update host: {}", req.host());
            ProxyValidator.checkHost(req.host());
            entity.setHost(req.host());
        }

        if (!ObjectUtils.nullSafeEquals(req.port(), entity.getPort())) {
            log.debug("Update port: {}", req.port());
            entity.setPort(req.port());
            ProxyValidator.checkPort(req.port());
            isUpdated = true;
        }

        if (!ObjectUtils.nullSafeEquals(req.username(), entity.getUsername())) {
            log.debug("Update username: {}", req.username());
            entity.setUsername(req.username());
            isUpdated = true;
        }

        if (!ObjectUtils.nullSafeEquals(req.password(), entity.getPassword())) {
            log.debug("Update password: {}", req.password());
            entity.setPassword(req.password());
            isUpdated = true;
        }

        if (!ObjectUtils.nullSafeEquals(req.status(), entity.getStatus())) {
            log.debug("Update status: {}", req.status());
            entity.setStatus(req.status());
            isUpdated = true;
        }

        if (!ObjectUtils.nullSafeEquals(req.type(), entity.getType())) {
            log.debug("Update type: {}", req.type());
            entity.setType(req.type());
            isUpdated = true;
        }

        if (!ObjectUtils.nullSafeEquals(req.shopId(), entity.getShop().getShopId())) {
            log.debug("Update shopId: {}", req.shopId());
            final var shop = shopStore.findById(req.shopId());
            entity.setShop(shop);
            isUpdated = true;
        }

        if (!ObjectUtils.nullSafeEquals(req.expiredAt(), entity.getExpiredAt())) {
            log.debug("Update expiredAt: {}", req.expiredAt());
            entity.setExpiredAt(req.expiredAt());
            isUpdated = true;
        }

        if (!ObjectUtils.nullSafeEquals(req.location(), entity.getLocation())) {
            log.debug("Update location: {}", req.location());
            entity.setLocation(req.location());
            isUpdated = true;
        }

        if (isUpdated) {
            entity = proxyStore.save(entity);
            log.debug("Proxy updated: {}", entity);
        }

        return new CommonProxyRes(entity);
    }

    @Override
    public CommonProxyRes findById(String proxyId) {
        log.info("Get proxy with id: {}", proxyId);
        var entity = proxyStore.findById(proxyId);
        return new CommonProxyRes(entity);
    }

    @Override
    public CommonPaginationResponse<CommonProxyRes> findAll(GetProxiesReq req) {
        log.info("Get proxies with request: {}", req);
        var page = proxyStore.get(req);
        return new CommonPaginationResponse<>(page, CommonProxyRes.from(page.getContent()));
    }

    @Override
    public List<CommonProxyRes> exists(List<CommonProxyRes> proxies) {
        log.info("Check exists proxies: {}", proxies);
        var formattedProxies = proxies.stream()
                .map(p -> String.format("%s:%s:%d", p.getType(), p.getHost(), p.getPort()))
                .toList();
        var foundProxies = proxyStore.findAllByHostAndPortAndType(formattedProxies);
        log.debug("Found proxies: {}", foundProxies);
        return CommonProxyRes.from(foundProxies);
    }

    @Override
    public List<CommonProxyRes> findAll() {
        log.info("Get all proxies");
        final var entities = proxyStore.findAll();
        return CommonProxyRes.from(entities);
    }

    @Override
    public ProxyStatisticRes getStatistic() {
        log.info("Get proxy statistic");

        final var proxies = proxyStore.findAll();

        var total = proxies.size();
        var active = 0;
        var inactive = 0;
        var expired = 0;
        var soonExpired = 0;

        var now = new Timestamp(System.currentTimeMillis());
        var currentLocalDateTime = now.toLocalDateTime();

        for (var proxy : proxies) {
            if (ProxyStatus.INACTIVE.equals(proxy.getStatus())) {
                inactive++;
            } else if (Objects.isNull(proxy.getExpiredAt())) {
                log.debug("Proxy {} has no expiredAt", proxy.getProxyId());
                active++;
            } else if (proxy.getExpiredAt().before(now)) {
                expired++;
            } else if (Duration.between(currentLocalDateTime, proxy.getExpiredAt().toLocalDateTime()).toDays() < 7) {
                soonExpired++;
            } else {
                active++;
            }
        }

        return ProxyStatisticRes.builder()
                .total(total)
                .active(active)
                .inactive(inactive)
                .expired(expired)
                .soonExpired(soonExpired)
                .build();
    }

    @Override
    public List<ReplaceProxyRes> replace(List<ReplaceProxyReq> proxies) {
        log.info("Replace proxies: {}", proxies);

        // Map of old host to new proxy
        var map = proxies.stream()
                .collect(Collectors.toMap(
                        ReplaceProxyReq::oldHost,
                        Function.identity()
                ));

        // List of replaced proxies
        var replacedProxies = new ArrayList<ReplaceProxyRes>();

        // Find all proxies by hosts. Then replace them
        final var oldProxies = proxyStore.findAllByHostIn(map.keySet());
        oldProxies.stream()
                .filter(proxy -> map.containsKey(proxy.getHost()))
                .forEach(proxy -> {
                    var req = map.get(proxy.getHost());
                    proxy.setHost(req.host());
                    proxy.setPort(req.port());
                    proxy.setUsername(req.username());
                    proxy.setPassword(req.password());

                    // TODO: Create enum for status
                    replacedProxies.add(new ReplaceProxyRes(req, "OK"));
                });

        // Save all replaced proxies
        this.proxyStore.saveAll(oldProxies);

        return replacedProxies;
    }
}
