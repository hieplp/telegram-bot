package dev.hieplp.telegram.bot.payload.game;

import dev.hieplp.telegram.bot.common.enums.game.GameStatus;
import dev.hieplp.telegram.bot.common.enums.game.GameType;
import dev.hieplp.telegram.bot.common.enums.game.QueryIdType;

import java.util.Map;

public record UpdateGameReq(
        String name,
        String description,
        String refLink,
        GameType type,
        GameStatus status,
        Long durationInSecs,
        String fileConfigName,
        Map<String, Object> additionalInfo,
        String botPeer,
        String botUrl,
        String botRef,
        QueryIdType queryIdType
) {
}
