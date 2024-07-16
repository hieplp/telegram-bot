package dev.hieplp.telegram.bot.store;

import dev.hieplp.telegram.bot.entity.ShopEntity;
import dev.hieplp.telegram.bot.payload.shop.GetShopsReq;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ShopStore {
    ShopEntity save(ShopEntity entity);

    ShopEntity findById(String shopId);

    Page<ShopEntity> getList(GetShopsReq req);

    List<ShopEntity> findAll();

    List<ShopEntity> findAllById(List<String> ids);
}
