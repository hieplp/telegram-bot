package dev.hieplp.telegram.bot.service;

import dev.hieplp.telegram.bot.common.model.MatchQuestProfile;
import io.vertx.core.Future;

import java.util.List;

public interface MatchQuestService {
    void register(List<MatchQuestProfile> matchQuestProfiles);

    void claim(String phone);

    Future<MatchQuestProfile> login(String phone, MatchQuestProfile profile);

    Future<MatchQuestProfile> getReward(String phone, MatchQuestProfile profile);

    Future<MatchQuestProfile> startFarming(String phone, MatchQuestProfile profile);

    Future<MatchQuestProfile> claim(String phone, MatchQuestProfile profile);
}
