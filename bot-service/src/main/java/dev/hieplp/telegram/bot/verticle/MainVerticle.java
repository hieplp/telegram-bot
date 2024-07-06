package dev.hieplp.telegram.bot.verticle;

import dev.hieplp.telegram.bot.common.annotation.Verticle;
import dev.hieplp.telegram.bot.common.constant.*;
import dev.hieplp.telegram.bot.common.model.*;
import dev.hieplp.telegram.bot.common.model.config.*;
import io.vertx.core.*;
import io.vertx.core.eventbus.EventBus;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.List;
import java.util.stream.Stream;

@Slf4j
public class MainVerticle extends AbstractVerticle {

    @Override
    public void start(Promise<Void> startPromise) throws Exception {
        log.info("Starting main verticle...");
        log.info("Loaded config: {}", context.config());
        Future.all(deployWorkers(
                        // Blum
                        BlumVerticle.class

                        // PocketFi
//                        PocketFiVerticle.class,

                        // Arix
//                        ArixVerticle.class,

                        // MatchQuest
//                        MatchQuestVerticle.class,

                        // Time Farm
//                        TimeFarmVerticle.class,

                        // Gamee
//                        GameeVerticle.class

                        // Cexp
//                        CexpVerticle.class,

                        // Cedex
//                        CedexVerticle.class
                ))
                .onComplete(ar -> {
                    if (ar.succeeded()) {
                        log.info("All verticles were deployed.");
                        startPromise.complete();
                        schedule();
                    } else {
                        log.error("Failed to deploy verticles.", ar.cause());
                        startPromise.fail(ar.cause());
                    }
                });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private void schedule() {
        log.info("Scheduling tasks...");
        scheduleBlum();
//        schedulePocketFi();
//        scheduleArix();
//        scheduleMatchQuest();
//        scheduleTimeFarm();
//        scheduleCexp();
//        scheduleCedex();
        //scheduleGamee();
        log.info("All tasks were scheduled.");
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private void scheduleBlum() {
        final var config = getConfig("blumConfig", BlumConfig.class);
        log.info("Loaded Blum config: {}", config);

        final var eventBus = vertx.eventBus();
        eventBus.request(BlumEvent.REGISTER, toJsonArray(config.getProfiles()))
                .onComplete((res) -> {
                    // Claim all Blum for the first time
                    claimAllBlum(config.getProfiles(), eventBus);

                    // Schedule to claim all Blum
                    var duration = Duration.ofMinutes(config.getDurationInMinutes()).toMillis();
                    var timerId = vertx.setPeriodic(duration, (id) -> claimAllBlum(config.getProfiles(), eventBus));
                    log.info("Blum timer id: {}", timerId);

                    // Play all Blum games
                    var playGameDuration = Duration.ofMinutes(config.getPlayGameDurationInMinutes()).toMillis();
                    var gameTimerId = vertx.setPeriodic(playGameDuration, (id) -> playAllBlumGames(config.getProfiles(), eventBus));
                    log.info("Blum game timer id: {}", gameTimerId);
                });
    }

    private void claimAllBlum(List<BlumProfile> profiles, EventBus eventBus) {
        profiles.forEach(profile -> eventBus.request(BlumEvent.CLAIM, profile.getPhone()));
    }

    private void playAllBlumGames(List<BlumProfile> profiles, EventBus eventBus) {
        profiles.stream()
                .filter(BlumProfile::getPlayGame)
                .forEach(profile -> eventBus.request(BlumEvent.GAME, profile.getPhone()));
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private void schedulePocketFi() {
        final var config = getConfig("pocketConfig", PocketFiConfig.class);
        log.info("Loaded PocketFi config: {}", config);

        final var eventBus = vertx.eventBus();
        eventBus.request(PocketFiEvent.REGISTER, toJsonArray(config.getProfiles()))
                .onComplete((res) -> {
                    // Claim all PocketFi for the first time
                    claimAllPocketFi(config.getProfiles(), eventBus);

                    // Schedule to claim all PocketFi every 60 minutes
                    var duration = Duration.ofMinutes(config.getDurationInMinutes()).toMillis();
                    var timerId = vertx.setPeriodic(duration, (id) -> claimAllPocketFi(config.getProfiles(), eventBus));
                    log.info("PocketFi timer id: {}", timerId);
                });
    }

    private void claimAllPocketFi(List<PocketFiProfile> profiles, EventBus eventBus) {
        profiles.forEach(profile -> eventBus.request(PocketFiEvent.CLAIM, profile.getPhone()));
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private void scheduleArix() {
        final var config = getConfig("arixConfig", ArixConfig.class);
        log.info("Loaded Arix config: {}", config);

        final var eventBus = vertx.eventBus();
        eventBus.request(ArixEvent.REGISTER, toJsonArray(config.getProfiles()))
                .onComplete((res) -> {
                    // When all Arix verticles are deployed, claim all Arix for the first time
                    claimAllArix(config.getProfiles(), eventBus);

                    // Schedule to claim all Arix every 60 minutes
                    var duration = Duration.ofMinutes(config.getDurationInMinutes()).toMillis();
                    var timerId = vertx.setPeriodic(duration, (id) -> claimAllArix(config.getProfiles(), eventBus));
                    log.info("Arix timer id: {}", timerId);
                });
    }

    private void claimAllArix(List<ArixProfile> profiles, EventBus eventBus) {
        profiles.forEach(profile -> eventBus.request(ArixEvent.CLAIM, profile.getPhone()));
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private void scheduleMatchQuest() {
        final var config = getConfig("matchQuestConfig", MatchQuestConfig.class);
        log.info("Loaded MatchQuest config: {}", config);

        final var eventBus = vertx.eventBus();
        eventBus.request(MatchQuestEvent.REGISTER, toJsonArray(config.getProfiles()))
                .onComplete((res) -> {
                    // Claim all MatchQuest for the first time
                    claimAllMatchQuest(config.getProfiles(), eventBus);

                    // Schedule to claim all MatchQuest every 60 minutes
                    var duration = Duration.ofMinutes(config.getDurationInMinutes()).toMillis();
                    var timerId = vertx.setPeriodic(duration, (id) -> claimAllMatchQuest(config.getProfiles(), eventBus));
                    log.info("MatchQuest timer id: {}", timerId);
                });
    }

    private void claimAllMatchQuest(List<MatchQuestProfile> profiles, EventBus eventBus) {
        profiles.forEach(profile -> eventBus.request(MatchQuestEvent.CLAIM, profile.getPhone()));
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private void scheduleCexp() {
        final var config = getConfig("cexpConfig", CexpConfig.class);
        log.info("Loaded Cexp config: {}", config);

        final var eventBus = vertx.eventBus();
        eventBus.request(CexpEvent.REGISTER, toJsonArray(config.getProfiles()))
                .onComplete((res) -> {
                    // Claim all Cexp for the first time
                    claimAllCexp(config.getProfiles(), eventBus);

                    // Schedule to claim all Cexp every 60 minutes
                    var duration = Duration.ofMinutes(config.getDurationInMinutes()).toMillis();
                    var timerId = vertx.setPeriodic(duration, (id) -> claimAllCexp(config.getProfiles(), eventBus));
                    log.info("Cexp timer id: {}", timerId);
                });
    }

    private void claimAllCexp(List<CexpProfile> profiles, EventBus eventBus) {
        profiles.forEach(profile -> eventBus.request(CexpEvent.CLAIM, profile.getPhone()));
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private void scheduleCedex() {
        final var config = getConfig("cedexConfig", CedexConfig.class);
        log.info("Loaded Cedex config: {}", config);

        final var eventBus = vertx.eventBus();
        eventBus.request(CedexEvent.REGISTER, toJsonArray(config.getProfiles()))
                .onComplete((res) -> {
                    // Claim all Cedex for the first time
                    claimAllCedex(config.getProfiles(), eventBus);

                    // Schedule to claim all Cedex based on the duration
                    var duration = Duration.ofMinutes(config.getDurationInMinutes()).toMillis();
                    var timerId = vertx.setPeriodic(duration, (id) -> claimAllCedex(config.getProfiles(), eventBus));
                    log.info("Cedex timer id: {}", timerId);
                });
    }

    private void claimAllCedex(List<CedexProfile> profiles, EventBus eventBus) {
        profiles.forEach(profile -> eventBus.request(CedexEvent.CLAIM, profile.getPhone()));
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private void scheduleTimeFarm() {
        final var config = getConfig("timeFarmConfig", TimeFarmConfig.class);
        log.info("Loaded TimeFarm config: {}", config);

        final var eventBus = vertx.eventBus();
        eventBus.request(TimeFarmEvent.REGISTER, toJsonArray(config.getProfiles()))
                .onComplete((res) -> {
                    // Claim all TimeFarm for the first time
                    claimAllTimeFarm(config.getProfiles(), eventBus);

                    // Schedule to claim all TimeFarm every 60 minutes
                    var duration = Duration.ofMinutes(config.getDurationInMinutes()).toMillis();
                    var timerId = vertx.setPeriodic(duration, (id) -> claimAllTimeFarm(config.getProfiles(), eventBus));
                    log.info("TimeFarm timer id: {}", timerId);
                });
    }

    private void claimAllTimeFarm(List<TimeFarmProfile> profiles, EventBus eventBus) {
        profiles.forEach(profile -> eventBus.request(TimeFarmEvent.CLAIM, profile.getPhone()));
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private void scheduleGamee() {
        final var config = getConfig("gameeConfig", GameeConfig.class);
        log.info("Loaded Gamee config: {}", config);

        final var eventBus = vertx.eventBus();
        eventBus.request(GameeEvent.REGISTER, toJsonArray(config.getProfiles()))
                .onComplete((res) -> {
                    // Claim all Gamee for the first time
                    claimAllGamee(config.getProfiles(), eventBus);

                    // Schedule to claim all Gamee every 60 minutes
                    var duration = Duration.ofMinutes(config.getDurationInMinutes()).toMillis();
                    var timerId = vertx.setPeriodic(duration, (id) -> claimAllGamee(config.getProfiles(), eventBus));
                    log.info("Gamee timer id: {}", timerId);
                });
    }

    private void claimAllGamee(List<GameeProfile> profiles, EventBus eventBus) {
        profiles.forEach(profile -> eventBus.request(GameeEvent.CLAIM, profile.getPhone()));
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private <T> T getConfig(String name, Class<T> clazz) {
        return config().getJsonObject(name).mapTo(clazz);
    }

    private <T> JsonArray toJsonArray(List<T> list) {
        return new JsonArray(list.stream().map(JsonObject::mapFrom).toList());
    }

    private Future<String> deployWorker(Class<?> clazz) {
        final var verticle = clazz.getAnnotation(Verticle.class);
        final var options = getDeploymentOptions(verticle.configuration());
        return vertx.deployVerticle(clazz.getName(), options);
    }

    private List<Future<String>> deployWorkers(Class<?>... classes) {
        return Stream.of(classes)
                .map(this::deployWorker)
                .toList();
    }

    private DeploymentOptions getDeploymentOptions(final String configName) {
        final var config = config().getJsonObject(configName);
        return new DeploymentOptions()
                .setConfig(config)
                .setThreadingModel(ThreadingModel.WORKER)
                .setWorkerPoolName("worker-" + configName)
                .setWorkerPoolSize(4);
    }
}
