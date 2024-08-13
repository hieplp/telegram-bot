package dev.hieplp.telegram.bot.service;

import dev.hieplp.telegram.bot.payload.CommonPaginationResponse;
import dev.hieplp.telegram.bot.payload.proxy.*;

import java.util.List;

public interface ProxyService {
    CommonProxyRes create(CreateProxyReq req);

    List<CommonProxyRes> create(List<CreateProxyReq> reqs);

    CommonProxyRes update(String proxyId, UpdateProxyReq req);

    CommonProxyRes findById(String proxyId);

    CommonPaginationResponse<CommonProxyRes> findAll(GetProxiesReq req);

    List<CommonProxyRes> exists(List<CommonProxyRes> proxies);

    List<CommonProxyRes> findAll();

    ProxyStatisticRes getStatistic();

    List<ReplaceProxyRes> replace(List<ReplaceProxyReq> proxies);
}
