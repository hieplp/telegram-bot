package dev.hieplp.telegram.bot.service;

import dev.hieplp.telegram.bot.payload.gameprofile.CommonGameProfileRes;
import dev.hieplp.telegram.bot.payload.gameprofile.SaveGameProfileReq;

import java.util.List;

public interface GameProfileService {
    CommonGameProfileRes save(SaveGameProfileReq req);

    List<CommonGameProfileRes> saveAll(List<SaveGameProfileReq> reqs);
}
