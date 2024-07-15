package dev.hieplp.telegram.bot.payload.shop;

import dev.hieplp.telegram.bot.common.enums.shop.ShopStatus;
import dev.hieplp.telegram.bot.entity.ShopEntity;
import dev.hieplp.telegram.bot.payload.provider.CommonProviderRes;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.util.ObjectUtils;

import java.sql.Timestamp;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommonShopRes {
    private String shopId;
    private String name;
    private String description;
    private String link;
    private ShopStatus status;
    private Timestamp createdAt;
    private CommonProviderRes provider;

    public CommonShopRes(ShopEntity entity) {
        BeanUtils.copyProperties(entity, this);
        this.provider = ObjectUtils.isEmpty(entity.getProvider()) ? null : new CommonProviderRes(entity.getProvider());
    }

    public static List<CommonShopRes> from(List<ShopEntity> entities) {
        return entities.stream().map(CommonShopRes::new).toList();
    }
}
