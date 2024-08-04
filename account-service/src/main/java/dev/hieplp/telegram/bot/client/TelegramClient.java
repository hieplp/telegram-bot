package dev.hieplp.telegram.bot.client;

import dev.hieplp.telegram.bot.payload.telegram.GetTelegramDataReq;
import dev.hieplp.telegram.bot.payload.telegram.TelegramDataRes;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(
        name = "telegram",
        url = "${service.telegram.url}"
)
public interface TelegramClient {

    @PostMapping("/telegram-data")
    TelegramDataRes getTelegramData(GetTelegramDataReq req);

}
