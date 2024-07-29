package dev.hieplp.telegram.bot.payload.profile;

import dev.hieplp.telegram.bot.common.enums.profile.ProfileLocation;
import dev.hieplp.telegram.bot.common.enums.profile.ProfileStatus;
import dev.hieplp.telegram.bot.common.enums.profile.ProfileType;
import dev.hieplp.telegram.bot.entity.ProfileEntity;
import dev.hieplp.telegram.bot.payload.group.CommonGroupRes;
import dev.hieplp.telegram.bot.payload.proxy.CommonProxyRes;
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
public class CommonProfileRes {
    private String profileId;
    private String phoneNumber;
    private String description;
    private ProfileStatus status;
    private ProfileType type;
    private CommonProxyRes proxy;
    private CommonShopRes shop;
    private CommonGroupRes group;
    private Timestamp createdAt;
    private ProfileLocation location;
    private String fa2Code;

    public CommonProfileRes(ProfileEntity entity) {
        BeanUtils.copyProperties(entity, this);
        this.proxy = Objects.nonNull(entity.getProxy()) ? new CommonProxyRes(entity.getProxy()) : null;
        this.shop = Objects.nonNull(entity.getShop()) ? new CommonShopRes(entity.getShop()) : null;
        this.group = Objects.nonNull(entity.getGroup()) ? new CommonGroupRes(entity.getGroup()) : null;
    }

    public static List<CommonProfileRes> from(List<ProfileEntity> entities) {
        return entities.stream().map(CommonProfileRes::new).toList();
    }
}
