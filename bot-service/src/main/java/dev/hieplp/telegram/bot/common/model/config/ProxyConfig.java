package dev.hieplp.telegram.bot.common.model.config;

import io.vertx.core.net.ProxyOptions;
import io.vertx.core.net.ProxyType;
import lombok.Data;

@Data
public class ProxyConfig {
    private String host;
    private Integer port;
    private String username;
    private String password;

    public ProxyOptions toProxyOptions() {
        return new ProxyOptions()
                .setHost(host)
                .setPort(port)
                .setUsername(username)
                .setPassword(password)
                .setType(ProxyType.HTTP);
    }
}
