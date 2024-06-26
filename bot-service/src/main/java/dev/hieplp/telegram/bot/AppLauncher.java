package dev.hieplp.telegram.bot;

import io.vertx.core.DeploymentOptions;
import io.vertx.core.Vertx;
import io.vertx.core.VertxOptions;
import io.vertx.core.impl.launcher.VertxCommandLauncher;
import io.vertx.core.impl.launcher.VertxLifecycleHooks;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class AppLauncher extends VertxCommandLauncher implements VertxLifecycleHooks {

    public static void main(String[] args) {
        final var launcher = new AppLauncher();
        launcher.dispatch(args);
    }

    @Override
    public void afterConfigParsed(JsonObject jsonObject) {

    }

    @Override
    public void beforeStartingVertx(VertxOptions vertxOptions) {
    }

    @Override
    public void afterStartingVertx(Vertx vertx) {
    }

    @Override
    public void beforeDeployingVerticle(DeploymentOptions deploymentOptions) {
    }

    @Override
    public void beforeStoppingVertx(Vertx vertx) {
    }

    @Override
    public void afterStoppingVertx() {
    }

    @Override
    public void handleDeployFailed(Vertx vertx, String s, DeploymentOptions deploymentOptions, Throwable throwable) {
    }

//    private Future<Void> handleBlum(BlumConfig config, ProfileModel profile) {
//
//
//    }
}
