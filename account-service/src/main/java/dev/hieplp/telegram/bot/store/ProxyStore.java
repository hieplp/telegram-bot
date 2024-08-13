package dev.hieplp.telegram.bot.store;

import dev.hieplp.telegram.bot.entity.ProxyEntity;
import dev.hieplp.telegram.bot.payload.proxy.GetProxiesReq;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Set;

public interface ProxyStore {
    ProxyEntity save(ProxyEntity entity);

    List<ProxyEntity> saveAll(List<ProxyEntity> entities);

    ProxyEntity findById(String proxyId);

    Page<ProxyEntity> get(GetProxiesReq req);

    List<ProxyEntity> findAllByHostAndPortAndType(List<String> proxies);

    List<ProxyEntity> findAll();

    List<ProxyEntity> findAllById(List<String> ids);

    List<ProxyEntity> findAllByHostIn(Set<String> hosts);
}
