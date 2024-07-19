package dev.hieplp.telegram.bot.service;

import dev.hieplp.telegram.bot.payload.CommonPaginationResponse;
import dev.hieplp.telegram.bot.payload.proxy.CommonProxyRes;
import dev.hieplp.telegram.bot.payload.proxy.CreateProxyReq;
import dev.hieplp.telegram.bot.payload.proxy.GetProxiesReq;
import dev.hieplp.telegram.bot.payload.proxy.UpdateProxyReq;

import java.util.List;

public interface ProxyService {
    CommonProxyRes create(CreateProxyReq req);

    List<CommonProxyRes> create(List<CreateProxyReq> reqs);

    CommonProxyRes update(String proxyId, UpdateProxyReq req);

    CommonProxyRes get(String proxyId);

    CommonPaginationResponse<CommonProxyRes> getList(GetProxiesReq req);

    List<CommonProxyRes> exists(List<CommonProxyRes> proxies);

    List<CommonProxyRes> getAll();
}
