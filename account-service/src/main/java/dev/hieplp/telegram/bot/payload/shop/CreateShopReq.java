package dev.hieplp.telegram.bot.payload.shop;

public record CreateShopReq(
        String name,
        String description,
        String link,
        String providerId
) {
}
