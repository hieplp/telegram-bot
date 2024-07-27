package dev.hieplp.telegram.bot.payload.shop;

import dev.hieplp.telegram.bot.payload.CommonPaginationRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class GetShopsReq extends CommonPaginationRequest {
    private String providerId;
}
