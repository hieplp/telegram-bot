package dev.hieplp.telegram.bot.common.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import dev.hieplp.telegram.bot.common.model.config.ProxyConfig;
import lombok.Data;
import org.apache.commons.lang3.ObjectUtils;

@Data
public class CommonProfile {
    private String phone;
    private String queryId;


    private String accessToken;
    private Long accessExpiredAt = 0L;

    private String refreshToken;
    private Long refreshExpiredAt = 0L;

    private ProxyConfig proxy;

    @JsonIgnore
    public Boolean isAccessExpired() {
        return ObjectUtils.isEmpty(accessToken)
                || System.currentTimeMillis() > accessExpiredAt;
    }

    @JsonIgnore
    public Boolean isRefreshExpired() {
        return ObjectUtils.isEmpty(refreshToken)
                || System.currentTimeMillis() > refreshExpiredAt;
    }
}
