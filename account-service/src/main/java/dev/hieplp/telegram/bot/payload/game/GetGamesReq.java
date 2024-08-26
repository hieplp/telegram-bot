package dev.hieplp.telegram.bot.payload.game;

import dev.hieplp.telegram.bot.payload.CommonPaginationRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class GetGamesReq extends CommonPaginationRequest {
    private String name;
}
