package dev.hieplp.telegram.bot.store;

import dev.hieplp.telegram.bot.entity.ProxyEntity;
import dev.hieplp.telegram.bot.payload.proxy.GetProxiesReq;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ProxyStore {
    ProxyEntity save(ProxyEntity entity);

    List<ProxyEntity> saveAll(List<ProxyEntity> entities);

    ProxyEntity get(String proxyId);

    Page<ProxyEntity> get(GetProxiesReq req);

    List<ProxyEntity> findAllByHostAndPortAndType(List<String> proxies);
}
