package dev.hieplp.telegram.bot.service;

import dev.hieplp.telegram.bot.payload.CommonPaginationResponse;
import dev.hieplp.telegram.bot.payload.profile.CommonProfileRes;
import dev.hieplp.telegram.bot.payload.profile.CreateProfileReq;
import dev.hieplp.telegram.bot.payload.profile.GetProfilesReq;
import dev.hieplp.telegram.bot.payload.profile.UpdateProfileReq;

import java.util.List;

public interface ProfileService {
    CommonProfileRes create(CreateProfileReq req);

    List<CommonProfileRes> create(List<CreateProfileReq> reqs);

    CommonProfileRes update(String profileId, UpdateProfileReq req);

    CommonProfileRes get(String profileId);

    CommonPaginationResponse<CommonProfileRes> findAll(GetProfilesReq req);

    List<CommonProfileRes> findAll();
}
