package dev.hieplp.telegram.bot.verticle;

import dev.hieplp.telegram.bot.common.annotation.Verticle;
import dev.hieplp.telegram.bot.common.constant.ArixEvent;
import dev.hieplp.telegram.bot.common.constant.BlumEvent;
import dev.hieplp.telegram.bot.common.constant.PocketFiEvent;
import dev.hieplp.telegram.bot.common.model.config.ArixConfig;
import dev.hieplp.telegram.bot.common.model.config.BlumConfig;
import dev.hieplp.telegram.bot.common.model.config.PocketFiConfig;
import dev.hieplp.telegram.bot.service.impl.BlumServiceImpl;
import io.vertx.core.*;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;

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
                        BlumVerticle.class,

                        // PocketFi
                        PocketFiVerticle.class,

                        // Arix
                        ArixVerticle.class
                ))
                .onComplete(ar -> {
                    if (ar.succeeded()) {
                        log.info("All verticles were deployed.");
                        startPromise.complete();

                        scheduleBlum();
                        schedulePocketFi();
                        scheduleArix();
                    } else {
                        log.error("Failed to deploy verticles.", ar.cause());
                        startPromise.fail(ar.cause());
                    }
                });
    }

    private void scheduleBlum() {
        final var blumConfigJs = config().getJsonObject("blumConfig");
        final var blumConfig = blumConfigJs.mapTo(BlumConfig.class);
        log.info("Loaded Blum config: {}", blumConfig);

        final var eventBus = vertx.eventBus();

        final var blumService = new BlumServiceImpl(vertx);

        vertx.setPeriodic(Duration.ofSeconds(10).toMillis(), (id) -> {
            blumConfig.getProfiles().forEach(profile -> {
                // Check if access token is valid
                // TODO: Check if token is expired
                if (ObjectUtils.isEmpty(profile.getAccessToken())) {
                    var token = blumService.renewAccessToken(profile);
                    profile.setAccessToken(token.getToken());
                }

                // Solve task
                if (profile.getTaskSolved()) {
                    eventBus.request(BlumEvent.SOLVE_TASK, JsonObject.mapFrom(profile));
                    profile.setTaskSolved(false);
                }

                // Play Game
                if (profile.getGamePlayed()) {
                    eventBus.request(BlumEvent.PLAY, JsonObject.mapFrom(profile));
                }

                // Claim
                eventBus.request(BlumEvent.CLAIM, JsonObject.mapFrom(profile));
            });
        });
    }

    private void schedulePocketFi() {
        final var config = getConfig("pocketConfig", PocketFiConfig.class);
        log.info("Loaded PocketFi config: {}", config);

        final var eventBus = vertx.eventBus();
        eventBus.request(PocketFiEvent.REGISTER, toJsonArray(config.getProfiles()))
                .onComplete((res) -> {
                    vertx.setPeriodic(Duration.ofMinutes(60).toMillis(), (id) -> {
                        config.getProfiles().forEach(profile -> {
                            eventBus.request(PocketFiEvent.CLAIM, profile.getPhone());
                        });
                    });
                });
    }

    private void scheduleArix() {
        final var config = getConfig("arixConfig", ArixConfig.class);
        log.info("Loaded Arix config: {}", config);

        final var eventBus = vertx.eventBus();
        eventBus.request(ArixEvent.REGISTER, toJsonArray(config.getProfiles()))
                .onComplete((res) -> {
                    vertx.setPeriodic(Duration.ofMinutes(60).toMillis(), (id) -> {
                        config.getProfiles().forEach(profile -> {
                            eventBus.request(ArixEvent.CLAIM, profile.getPhone());
                        });
                    });
                });
    }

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
