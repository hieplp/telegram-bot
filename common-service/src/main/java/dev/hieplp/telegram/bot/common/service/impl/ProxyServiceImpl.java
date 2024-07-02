package dev.hieplp.telegram.bot.common.service.impl;

import dev.hieplp.telegram.bot.common.model.BaseProxy;
import dev.hieplp.telegram.bot.common.service.ProxyService;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

import static dev.hieplp.telegram.bot.common.verticle.BaseVerticle.PROXIES;

@Slf4j
public class ProxyServiceImpl implements ProxyService {


    @Override
    public void handleRegister(List<BaseProxy> proxies) {
        log.info("Register proxies: {}", proxies.size());
        log.debug("Register proxies: {}", proxies);
        proxies.forEach(proxy -> PROXIES.put(proxy.getProxyId(), proxy));
    }
}
