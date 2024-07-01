package dev.hieplp.telegram.bot.service;

import dev.hieplp.telegram.bot.common.model.BlumProfile;
import io.vertx.core.Future;

import java.util.List;

public interface BlumService {

    void register(List<BlumProfile> blumProfiles);

    void claim(String phone);

    Future<BlumProfile> getAccessToken(String phone, BlumProfile profile);

    Future<BlumProfile> getRefreshToken(String phone, BlumProfile profile);

    Future<BlumProfile> renewAccessToken(String phone, BlumProfile profile);

    Future<BlumProfile> checkin(String phone, BlumProfile profile);

    Future<BlumProfile> getBalance(String phone, BlumProfile profile);

    Future<BlumProfile> claim(String phone, BlumProfile profile);

    Future<BlumProfile> startFarm(String phone, BlumProfile profile);

    Future<BlumProfile> completeAllTasks(String phone, BlumProfile profile);

    Future<String> startTask(String taskId, BlumProfile profile);

    Future<String> claimTask(String taskId, BlumProfile profile);

    void playGames(String phone);

    Future<BlumProfile> playGames(String phone, BlumProfile profile);

    Future<String> playGame(String phone, BlumProfile profile);
}
