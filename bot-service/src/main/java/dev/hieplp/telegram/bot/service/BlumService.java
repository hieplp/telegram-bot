package dev.hieplp.telegram.bot.service;

import dev.hieplp.telegram.bot.common.model.BlumProfile;
import dev.hieplp.telegram.bot.common.model.TokenModel;

public interface BlumService {
    TokenModel renewAccessToken(BlumProfile profile);
}
