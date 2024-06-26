package dev.hieplp.telegram.bot.verticle;

import dev.hieplp.telegram.bot.common.annotation.Verticle;
import dev.hieplp.telegram.bot.common.constant.BlumEvent;
import dev.hieplp.telegram.bot.common.model.config.BlumConfig;
import dev.hieplp.telegram.bot.service.impl.BlumServiceImpl;
import io.vertx.core.*;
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
                        BlumVerticle.class,
//                        BlumVerticle.class,
                        BlumVerticle.class
                ))
                .onComplete(ar -> {
                    if (ar.succeeded()) {
                        log.info("All verticles were deployed.");
                        startPromise.complete();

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
                    } else {
                        log.error("Failed to deploy verticles.", ar.cause());
                        startPromise.fail(ar.cause());
                    }
                });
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
