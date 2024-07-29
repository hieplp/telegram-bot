package dev.hieplp.telegram.bot.payload.gameprofile;

import dev.hieplp.telegram.bot.entity.GameProfileEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Objects;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MiniGameProfileRes {
    private String id;
    private String queryId;
    private String proxyId;

    public MiniGameProfileRes(GameProfileEntity entity) {
        this.queryId = entity.getQueryId();
        this.id = entity.getProfile().getPhoneNumber();
        this.proxyId = Objects.nonNull(entity.getProfile().getProxy()) ? entity.getProfile().getProxy().getProxyId() : null;
    }
}
