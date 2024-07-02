package dev.hieplp.telegram.bot.common.service;

import dev.hieplp.telegram.bot.common.model.BaseProxy;

import java.util.List;

public interface ProxyService {
    void handleRegister(List<BaseProxy> proxies);
}
