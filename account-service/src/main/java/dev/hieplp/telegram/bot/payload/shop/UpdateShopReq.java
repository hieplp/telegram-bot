package dev.hieplp.telegram.bot.payload.shop;

import dev.hieplp.telegram.bot.common.enums.shop.ShopStatus;

public record UpdateShopReq(
        String name,
        String description,
        String link,
        String providerId,
        ShopStatus status
) {
}
