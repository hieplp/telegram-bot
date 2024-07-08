package dev.hieplp.telegram.bot.common.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.vertx.core.net.ProxyOptions;
import io.vertx.core.net.ProxyType;
import lombok.Data;

@Data
public class BaseProxy {
    private String proxyId;
    private String host;
    private Integer port;
    private String username;
    private String password;

    @JsonIgnore
    public ProxyOptions toProxyOptions() {
        return new ProxyOptions()
                .setHost(host)
                .setPort(port)
                .setUsername(username)
                .setPassword(password)
                .setType(ProxyType.HTTP)
                ;
    }
}
