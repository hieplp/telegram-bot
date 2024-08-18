package dev.hieplp.telegram.bot.common.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Data
@Accessors(chain = true)
public class BaseProfile implements Serializable {

    private String id;

    private String queryId;

    private String proxyId;

    // Access token
    private String accessToken;
    private Long accessExpiredAt = 0L;

    // Refresh token
    private String refreshToken;
    private Long refreshExpiredAt = 0L;

    @JsonIgnore
    public Boolean isAccessTokenExpired() {
        return !isAccessTokenValid();
    }

    @JsonIgnore
    public Boolean isAccessTokenValid() {
        return accessToken != null && System.currentTimeMillis() < accessExpiredAt;
    }

    @JsonIgnore
    public Boolean isRefreshTokenExpired() {
        return !isRefreshTokenValid();
    }

    @JsonIgnore
    public Boolean isRefreshTokenValid() {
        return refreshToken != null && System.currentTimeMillis() < refreshExpiredAt;
    }
}
