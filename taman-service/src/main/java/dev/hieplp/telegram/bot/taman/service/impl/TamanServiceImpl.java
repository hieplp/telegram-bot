package dev.hieplp.telegram.bot.taman.service.impl;

import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.taman.config.Profile;
import dev.hieplp.telegram.bot.taman.config.Quest;
import dev.hieplp.telegram.bot.taman.config.Task;
import dev.hieplp.telegram.bot.taman.service.TamanService;
import dev.hieplp.telegram.bot.taman.util.TamanUtil;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.List;

import static dev.hieplp.telegram.bot.taman.verticle.TamanVerticle.PROFILES;

@Slf4j
@RequiredArgsConstructor
public class TamanServiceImpl implements TamanService {

    private static final String HOST = "https://api.taman.fun";

    private static final String R_LAST_MINING_IN_SECOND = "lastMiningInSecond";
    private static final String R_SECONDS_TO_FILL = "secondsToFill";
    private static final String R_ID = "id";
    private static final String R_STATUS = "status";
    private static final String R_TYPE = "type";
    private static final String R_DAILY = "daily";
    private static final String R_MAIN = "main";
    private static final String R_PARTNER = "partner";
    private static final String R_TASKS = "tasks";
    private static final String R_QUEST_ID = "questId";
    private static final String R_TASK_ID = "taskId";
    private static final String R_TELE_ID = "teleId";

    private static final String S_UNDONE = "Undone";
    private static final String S_FINISHED = "Finished";
    private static final String S_PENDING = "Pending";
    private static final String S_DONE = "Done";
    private static final String S_DOING = "Doing";

    private static final String T_SOCIAL = "Social";

    private final Vertx vertx;

    @Override
    public void register(List<Profile> profiles) {
        log.info("Register profiles: {}", profiles);
        profiles.forEach(profile -> {
            var t = profile.getQueryId().split("\\|");
            profile.setTelegramId(t[0]);
            profile.setQueryId(t[1]);
            this.save(profile);
        });
        log.debug("Registered profiles: {}", PROFILES);
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void claimFarm(String id) {
        log.info("Claim farm with id: {}", id);

        // Get profile
        var profile = PROFILES.get(id);

        // Check can claim farm
        if (profile.canNotClaim()) {
            log.warn("Can not claim farm: {}, nextClaimedAt: {}", profile.getId(), profile.getNextClaimedAt());
            return;
        }

        profile = Future.await(this.getMiningInfo(profile));

        if (profile.canNotClaim()) {
            log.warn("Still can not claim farm: {}, nextClaimedAt: {}", profile.getId(), profile.getNextClaimedAt());
            return;
        }

        // Claim farm
        Future.await(claimFarm(profile)
                .onSuccess(res -> log.info("Claim farm successfully"))
                .onFailure(err -> log.error("Claim farm failed: ", err)));
    }

    @Override
    public Future<Profile> getMiningInfo(Profile profile) {
        log.info("Get mining info for profile: {}", profile);

        if (profile.canNotClaim()) {
            log.warn("Can not get mining info: {}", profile);
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            var headers = TamanUtil.getHeaders(profile);
            WebUtil.get(vertx, HOST + "/mining", profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get mining info successfully: {}", buffer);
                        var data = TamanUtil.toData(buffer);

                        //
                        var lastMiningInSecond = data.getLong(R_LAST_MINING_IN_SECOND, 0L);
                        var secondsToFill = data.getLong(R_SECONDS_TO_FILL, 0L);
                        var nextMiningInSecond = lastMiningInSecond + secondsToFill;
                        profile.setNextClaimedAt(Duration.ofSeconds(nextMiningInSecond).toMillis());

                        //
                        this.save(profile);

                        promise.complete(profile);
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> claimFarm(Profile profile) {
        log.info("Claim farm for profile: {}", profile);
        return Future.future(promise -> {
            var payload = new JsonObject();
            var headers = TamanUtil.getHeaders(profile, payload);
            WebUtil.post(vertx, HOST + "/mining", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Claim farm successfully: {}", buffer);
                        var data = TamanUtil.toData(buffer);

                        profile.setNextClaimedAt(System.currentTimeMillis() + Duration.ofHours(2).toMillis());
                        this.save(profile);

                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public void claimTasks(String id) {
        log.info("Claim tasks with id: {}", id);

        //
        var profile = PROFILES.get(id);

        //
        var quests = Future.await(this.getQuests(profile));

        //
        quests.forEach(quest -> {
            switch (quest.getStatus()) {
                case S_FINISHED -> log.info("Quest is finished: {}", quest.getQuestId());
                case S_DOING -> log.info("Quest is doing: {}", quest.getQuestId());
                case S_DONE -> {
                    log.info("Quest is done: {}", quest.getQuestId());
                    Future.await(this.returnQuest(profile, quest));
                }
                case S_PENDING -> {
                    log.info("Quest is pending: {}", quest.getQuestId());
                    quest.getTasks()
                            .stream()
                            .filter(task -> T_SOCIAL.equals(task.getType()))
                            .forEach(task -> {
                                Future.await(this.doTask(profile, task));
                            });
                }
            }
        });
    }

    @Override
    public Future<List<Quest>> getQuests(Profile profile) {
        log.info("Get quests for profile: {}", profile);
        return Future.future(promise -> {
            var headers = TamanUtil.getHeaders(profile);
            WebUtil.get(vertx, HOST + "/quests", profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get tasks successfully: {}", buffer);

                        var data = TamanUtil.toData(buffer);

                        // Prepare quests
                        var dailyQuests = data.getJsonArray(R_DAILY);
                        var mainQuests = data.getJsonArray(R_MAIN);
                        var partnerQuests = data.getJsonArray(R_PARTNER);
                        var quests = dailyQuests
                                .addAll(mainQuests)
                                .addAll(partnerQuests);

                        // Quests
                        var questList = quests.stream()
                                .map(quest -> (JsonObject) quest)
                                .map(quest -> {
                                    var questId = quest.getLong(R_ID);
                                    var questStatus = quest.getString(R_STATUS);

                                    // Tasks
                                    var taskList = quest.getJsonArray(R_TASKS)
                                            .stream()
                                            .map(taskJs -> (JsonObject) taskJs)
                                            .map(task -> Task.builder()
                                                    .taskId(task.getLong(R_ID))
                                                    .status(task.getString(R_STATUS))
                                                    .type(task.getString(R_TYPE))
                                                    .build())
                                            .toList();

                                    //
                                    return Quest.builder()
                                            .questId(questId)
                                            .status(questStatus)
                                            .tasks(taskList)
                                            .build();
                                })
                                .toList();

                        promise.complete(questList);
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> returnQuest(Profile profile, Quest quest) {
        log.info("Return quest for profile: {}, quest: {}", profile, quest);
        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            payload.put(R_QUEST_ID, quest.getQuestId());
            //
            var headers = TamanUtil.getHeaders(profile, payload);
            //
            WebUtil.post(vertx, HOST + "/return-quest", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Return quest successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> doTask(Profile profile, Task task) {
        log.info("Do task for profile: {}, task: {}", profile, task);
        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            payload.put(R_TASK_ID, task.getTaskId());
            payload.put(R_TELE_ID, profile.getTelegramId());
            //
            var headers = TamanUtil.getHeaders(profile, payload);
            //
            WebUtil.post(vertx, HOST + "/take-task", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Do task successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private void save(Profile profile) {
        PROFILES.put(profile.getId(), profile);
        log.debug("Saved profile: {}", profile);
    }

}
