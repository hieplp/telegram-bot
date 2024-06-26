package dev.hieplp.telegram.bot.payload.blum;

import io.vertx.core.json.Json;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RenewAccessTokenReq {

    private String query;

    public String toJson() {
        return Json.encode(this);
    }
}
