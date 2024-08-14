package dev.hieplp.telegram.bot.kolo.service;

import dev.hieplp.telegram.bot.kolo.config.CheckIn;
import dev.hieplp.telegram.bot.kolo.config.Profile;
import dev.hieplp.telegram.bot.kolo.config.Quiz;
import io.vertx.core.Future;

import java.util.List;

public interface KoloService {
    void register(List<Profile> profiles);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void claim(String id);

    Future<Boolean> getQuiz(Profile profile);

    Future<List<Quiz>> getQuizList(Profile profile);

    Future<Void> saveQuizAnswer(Profile profile, List<Quiz> answers);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    void checkin(String id);

    Future<CheckIn> getCheckinStatus(Profile profile);


    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    Future<Void> initTask(Profile profile, Integer taskId);

    Future<Void> claimTask(Profile profile, Integer taskId);

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    Future<Profile> login(String id);

}
