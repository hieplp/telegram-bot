package dev.hieplp.telegram.bot.service;

import dev.hieplp.telegram.bot.common.model.CexpProfile;
import io.vertx.core.Future;

import java.util.List;

public interface CexpService {
    void register(List<CexpProfile> cexpProfiles);

    void claim(String phone);

    Future<CexpProfile> getUserInfo(String phone, CexpProfile profile);

    Future<CexpProfile> claimTaps(String phone, CexpProfile profile);

    Future<CexpProfile> claim(String phone, CexpProfile profile);

    Future<CexpProfile> start(String phone, CexpProfile profile);

    Future<CexpProfile> claimAllTasks(String phone, CexpProfile profile);

    Future<String> claimTask(String taskId, CexpProfile profile);

    Future<String> checkTask(String taskId, CexpProfile profile);

    Future<String> startTask(String taskId, CexpProfile profile);
}
