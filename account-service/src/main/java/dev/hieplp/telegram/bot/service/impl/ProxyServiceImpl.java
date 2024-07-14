package dev.hieplp.telegram.bot.service.impl;

import dev.hieplp.telegram.bot.common.enums.proxy.ProxyStatus;
import dev.hieplp.telegram.bot.common.validator.ProxyValidator;
import dev.hieplp.telegram.bot.entity.ProxyEntity;
import dev.hieplp.telegram.bot.payload.CommonPaginationResponse;
import dev.hieplp.telegram.bot.payload.proxy.CommonProxyRes;
import dev.hieplp.telegram.bot.payload.proxy.CreateProxyReq;
import dev.hieplp.telegram.bot.payload.proxy.GetProxiesReq;
import dev.hieplp.telegram.bot.payload.proxy.UpdateProxyReq;
import dev.hieplp.telegram.bot.service.ProxyService;
import dev.hieplp.telegram.bot.store.ProxyStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProxyServiceImpl implements ProxyService {

    private final ProxyStore proxyStore;

    @Override
    public CommonProxyRes create(CreateProxyReq req) {
        log.info("Create proxy with request: {}", req);

        ProxyValidator.checkHost(req.host());
        ProxyValidator.checkPort(req.port());

        var entity = new ProxyEntity();
        BeanUtils.copyProperties(req, entity);
        entity.setStatus(ProxyStatus.ACTIVE);
        entity = proxyStore.save(entity);
        log.debug("Proxy created: {}", entity);

        return new CommonProxyRes(entity);
    }

    @Override
    public List<CommonProxyRes> create(List<CreateProxyReq> reqs) {
        log.info("Create proxies with request: {}", reqs);

        var entities = reqs.stream()
                .map(req -> {

                    ProxyValidator.checkHost(req.host());
                    ProxyValidator.checkPort(req.port());

                    var entity = new ProxyEntity();
                    BeanUtils.copyProperties(req, entity);
                    entity.setStatus(ProxyStatus.ACTIVE);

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

        if (isUpdated) {
            entity = proxyStore.save(entity);
            log.debug("Proxy updated: {}", entity);
            return new CommonProxyRes(entity);
        }

        return new CommonProxyRes(entity);
    }

    @Override
    public CommonProxyRes get(String proxyId) {
        log.info("Get proxy with id: {}", proxyId);
        var entity = proxyStore.findById(proxyId);
        return new CommonProxyRes(entity);
    }

    @Override
    public CommonPaginationResponse<CommonProxyRes> getList(GetProxiesReq req) {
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
}
