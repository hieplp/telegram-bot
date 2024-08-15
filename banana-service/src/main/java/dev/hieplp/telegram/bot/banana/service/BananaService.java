package dev.hieplp.telegram.bot.banana.service;

import dev.hieplp.telegram.bot.banana.config.BananaInfo;
import dev.hieplp.telegram.bot.banana.config.LotteryInfo;
import dev.hieplp.telegram.bot.banana.config.Profile;
import dev.hieplp.telegram.bot.banana.config.UserInfo;
import io.vertx.core.Future;

import java.util.List;

public interface BananaService {

    void register(List<Profile> profiles);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void claimClicks(String id);

    Future<Void> claimClicks(Profile profile, Integer clicks);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void claimLottery(String id);

    Future<Void> claimLottery(Profile profile);

    Future<Void> doLottery(Profile profile);

    Future<LotteryInfo> getLotteryInfo(Profile profile);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void swapBanana(String id);

    Future<BananaInfo> getBananaInfo(Profile profile);

    Future<Void> swapBanana(Profile profile, BananaInfo banana);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    Future<Profile> login(String id);

    Future<UserInfo> getUserInfo(Profile profile);

}
