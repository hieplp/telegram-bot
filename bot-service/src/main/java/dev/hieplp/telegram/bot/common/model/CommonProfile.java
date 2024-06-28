package dev.hieplp.telegram.bot.common.model;

import dev.hieplp.telegram.bot.common.model.config.ProxyConfig;
import lombok.Data;

@Data
public class CommonProfile {
    private String phone;
    private String queryId;
    private String accessToken;
    private String refreshToken;
    private Long expiredAt;
    private ProxyConfig proxy;
}
