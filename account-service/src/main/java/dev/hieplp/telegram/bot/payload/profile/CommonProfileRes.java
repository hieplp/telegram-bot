package dev.hieplp.telegram.bot.payload.profile;

import dev.hieplp.telegram.bot.common.enums.profile.ProfileStatus;
import dev.hieplp.telegram.bot.common.enums.profile.ProfileType;
import dev.hieplp.telegram.bot.entity.ProfileEntity;
import dev.hieplp.telegram.bot.payload.proxy.CommonProxyRes;
import dev.hieplp.telegram.bot.payload.shop.CommonShopRes;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.BeanUtils;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommonProfileRes {
    private String profileId;
    private String phoneNumber;
    private ProfileStatus status;
    private ProfileType type;
    private CommonProxyRes proxy;
    private CommonShopRes shop;

    public CommonProfileRes(ProfileEntity entity) {
        BeanUtils.copyProperties(entity, this);
        this.proxy = new CommonProxyRes(entity.getProxy());
        this.shop = new CommonShopRes(entity.getShop());
    }
}
