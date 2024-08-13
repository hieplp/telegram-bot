package dev.hieplp.telegram.bot.kolo.service;

import dev.hieplp.telegram.bot.kolo.config.Profile;
import dev.hieplp.telegram.bot.kolo.config.Quiz;
import dev.hieplp.telegram.bot.kolo.config.Task;
import io.vertx.core.Future;

import java.util.List;

public interface KoloService {
    void register(List<Profile> profiles);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void claim(String id);

    Future<Boolean> getQuiz(Profile profile);

    Future<List<Quiz>> getQuizList(Profile profile);

    Future<Void> saveQuizAnswer(Profile profile, List<Quiz> answers);

    Future<Profile> getBalance(Profile profile);

    Future<Void> claimFarming(Profile profile);

    Future<Profile> startFarming(Profile profile);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void checkin(String id);

    Future<Boolean> getCheckinStatus(Profile profile);

    Future<Void> claimCheckin(Profile profile);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void claimTasks(String id);

    Future<List<Task>> getTasks(Profile profile);

    Future<Void> claimTask(Profile profile, String taskId);

    Future<Void> startTask(Profile profile, String taskId);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    Future<Void> login(String id);

    Future<Void> renewRefreshToken(Profile profile);

    Future<Void> renewAccessToken(Profile profile);
}
