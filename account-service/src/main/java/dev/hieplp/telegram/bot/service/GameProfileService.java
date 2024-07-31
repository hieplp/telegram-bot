package dev.hieplp.telegram.bot.service;

import dev.hieplp.telegram.bot.payload.CommonPaginationResponse;
import dev.hieplp.telegram.bot.payload.gameprofile.CommonGameProfileRes;
import dev.hieplp.telegram.bot.payload.gameprofile.GameProfileStatisticRes;
import dev.hieplp.telegram.bot.payload.gameprofile.GetGameProfilesReq;
import dev.hieplp.telegram.bot.payload.gameprofile.SaveGameProfileReq;

import java.util.List;
import java.util.Map;

public interface GameProfileService {
    CommonGameProfileRes save(String gameId, SaveGameProfileReq req);

    List<CommonGameProfileRes> saveAll(String gameId, List<SaveGameProfileReq> reqs);

    CommonPaginationResponse<CommonGameProfileRes> findAll(String gameId, GetGameProfilesReq req);

    Map<String, Object> getAllProfilesConfig(String gameId);

    GameProfileStatisticRes getStatistics(String gameId);

    CommonGameProfileRes saveTData(String gameId, String profileId);
}
