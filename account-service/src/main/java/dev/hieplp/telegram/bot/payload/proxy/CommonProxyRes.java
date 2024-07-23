package dev.hieplp.telegram.bot.payload.proxy;

import dev.hieplp.telegram.bot.common.enums.proxy.ProxyLocation;
import dev.hieplp.telegram.bot.common.enums.proxy.ProxyStatus;
import dev.hieplp.telegram.bot.common.enums.proxy.ProxyType;
import dev.hieplp.telegram.bot.entity.ProxyEntity;
import dev.hieplp.telegram.bot.payload.shop.CommonShopRes;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.BeanUtils;

import java.sql.Timestamp;
import java.util.List;
import java.util.Objects;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommonProxyRes {
    private String proxyId;
    private String host;
    private Integer port;
    private String username;
    private String password;
    private ProxyStatus status;
    private ProxyType type;
    private Timestamp expiredAt;
    private Timestamp createdAt;
    private ProxyLocation location;
    private int profileCount;
    private CommonShopRes shop;

    public CommonProxyRes(ProxyEntity entity) {
        BeanUtils.copyProperties(entity, this);
        this.shop = Objects.nonNull(entity.getShop()) ? new CommonShopRes(entity.getShop()) : null;
        this.profileCount = Objects.nonNull(entity.getProfiles()) ? entity.getProfiles().size() : 0;
    }

    public static List<CommonProxyRes> from(List<ProxyEntity> entities) {
        return entities.stream().map(CommonProxyRes::new).toList();
    }
}
