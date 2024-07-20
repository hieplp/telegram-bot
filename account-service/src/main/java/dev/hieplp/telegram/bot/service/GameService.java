package dev.hieplp.telegram.bot.service;

import dev.hieplp.telegram.bot.payload.CommonPaginationResponse;
import dev.hieplp.telegram.bot.payload.game.CommonGameRes;
import dev.hieplp.telegram.bot.payload.game.CreateGameReq;
import dev.hieplp.telegram.bot.payload.game.GetGamesReq;
import dev.hieplp.telegram.bot.payload.game.UpdateGameReq;

import java.util.List;

public interface GameService {
    CommonGameRes create(CreateGameReq req);

    CommonGameRes update(String gameId, UpdateGameReq req);

    CommonGameRes findById(String gameId);

    List<CommonGameRes> findAll();

    CommonPaginationResponse<CommonGameRes> findAll(GetGamesReq req);
}
