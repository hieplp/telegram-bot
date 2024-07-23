package dev.hieplp.telegram.bot.common.utils;

import dev.hieplp.telegram.bot.entity.GroupEntity;
import dev.hieplp.telegram.bot.entity.ProfileEntity;
import dev.hieplp.telegram.bot.entity.ProxyEntity;
import dev.hieplp.telegram.bot.entity.ShopEntity;

public class ObjUtils {
    public static <T> T getOrDefault(T value, T defaultValue) {
        return value == null ? defaultValue : value;
    }

    public static boolean isProxyChanged(String newProxyId, ProxyEntity oldProxy) {
        return newProxyId != null && (oldProxy == null || !newProxyId.equals(oldProxy.getProxyId()));
    }

    public static boolean isProfileChanged(String newProfileId, ProfileEntity oldProfile) {
        return newProfileId != null && (oldProfile == null || !newProfileId.equals(oldProfile.getProfileId()));
    }

    public static boolean isGroupChanged(String newGroupId, GroupEntity oldGroup) {
        return newGroupId != null && (oldGroup == null || !newGroupId.equals(oldGroup.getGroupId()));
    }

    public static boolean isShopChanged(String newShopId, ShopEntity oldShop) {
        return newShopId != null && (oldShop == null || !newShopId.equals(oldShop.getShopId()));
    }


}
