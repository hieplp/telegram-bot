package dev.hieplp.telegram.bot.common.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Objects;

@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class BaseProfile implements Serializable {

    private String id;

    private String queryId;

    private String proxyId;

    private BaseProxy proxy;

    // Access token
    private String accessToken;
    private Long accessExpiredAt = 0L;

    // Refresh token
    private String refreshToken;
    private Long refreshExpiredAt = 0L;

    public BaseProfile() {
    }

    public BaseProfile(BaseProfile profile) {
        this.id = profile.getId();
        this.queryId = profile.getQueryId();
        this.proxy = profile.getProxy();
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Data changes
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public boolean isChanged(BaseProfile profile) {
        return (Objects.deepEquals(id, profile.getId())
                && Objects.deepEquals(queryId, profile.getQueryId())
                && Objects.deepEquals(proxy, profile.getProxy()));
    }

    public void update(BaseProfile profile) {
        this.id = profile.getId();
        this.queryId = profile.getQueryId();
        this.proxy = profile.getProxy();
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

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
