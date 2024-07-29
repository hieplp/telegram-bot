package dev.hieplp.telegram.bot.payload.gameprofile;

import dev.hieplp.telegram.bot.entity.ProxyEntity;
import lombok.Data;

@Data
public class MiniProxyRes {
    private String proxyId;
    private String host;
    private int port;
    private String username;
    private String password;

    public MiniProxyRes(ProxyEntity entity) {
        this.proxyId = entity.getProxyId();
        this.host = entity.getHost();
        this.port = entity.getPort();
        this.username = entity.getUsername();
        this.password = entity.getPassword();
    }
}
