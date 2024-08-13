package dev.hieplp.telegram.bot.store.impl;

import dev.hieplp.telegram.bot.common.exception.NotFoundException;
import dev.hieplp.telegram.bot.entity.ProxyEntity;
import dev.hieplp.telegram.bot.payload.proxy.GetProxiesReq;
import dev.hieplp.telegram.bot.repository.ProxyRepository;
import dev.hieplp.telegram.bot.store.ProxyStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProxyStoreImpl implements ProxyStore {

    private final ProxyRepository repository;

    @Override
    public ProxyEntity save(ProxyEntity entity) {
        log.info("Save proxy entity: {}", entity);
        return repository.save(entity);
    }

    @Override
    public List<ProxyEntity> saveAll(List<ProxyEntity> entities) {
        log.info("Save all proxy entities: {}", entities);
        return repository.saveAll(entities);
    }

    @Override
    public ProxyEntity findById(String proxyId) {
        log.info("Get proxy entity by id: {}", proxyId);
        return repository.findById(proxyId)
                .orElseThrow(() -> {
                    log.warn("Proxy not found with id: {}", proxyId);
                    return new NotFoundException("Proxy not found");
                });
    }

    @Override
    public Page<ProxyEntity> get(GetProxiesReq req) {
        log.info("Get proxies with request: {}", req);
        return repository.findAll(req.toPageable());
    }


    @Override
    public List<ProxyEntity> findAllByHostAndPortAndType(List<String> proxies) {
        log.info("Find all proxies by list of proxies: {}", proxies);
        return repository.findAllByHostAndPortAndType(proxies);
    }

    @Override
    public List<ProxyEntity> findAll() {
        log.info("Find all proxies");
        return repository.findAll();
    }

    @Override
    public List<ProxyEntity> findAllById(List<String> ids) {
        log.info("Find all proxies by ids: {}", ids);
        return repository.findAllById(ids);
    }

    @Override
    public List<ProxyEntity> findAllByHostIn(Set<String> hosts) {
        log.info("Find all proxies by hosts: {}", hosts);
        return repository.findAllByHostIn(hosts);
    }
}
