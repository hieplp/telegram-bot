package dev.hieplp.telegram.bot.payload.proxy;

import dev.hieplp.telegram.bot.common.enums.proxy.ProxyStatus;
import dev.hieplp.telegram.bot.common.enums.proxy.ProxyType;
import dev.hieplp.telegram.bot.entity.ProxyEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.BeanUtils;

import java.sql.Timestamp;
import java.util.List;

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
    private int profileCount;

    public CommonProxyRes(ProxyEntity entity) {
        BeanUtils.copyProperties(entity, this);
    }

    public static List<CommonProxyRes> from(List<ProxyEntity> entities) {
        return entities.stream().map(CommonProxyRes::new).toList();
    }
}
