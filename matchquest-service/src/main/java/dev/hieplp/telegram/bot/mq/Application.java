package dev.hieplp.telegram.bot.mq;

import io.vertx.core.DeploymentOptions;
import io.vertx.core.Vertx;
import io.vertx.core.VertxOptions;
import io.vertx.core.impl.launcher.VertxCommandLauncher;
import io.vertx.core.impl.launcher.VertxLifecycleHooks;
import io.vertx.core.json.JsonObject;

import javax.net.ssl.SSLContext;

public class Application extends VertxCommandLauncher implements VertxLifecycleHooks {


    public static void configureSSL() {
        try {


            // Set the SSL/TLS protocols
            SSLContext sslContext = SSLContext.getInstance("TLSv1.2");
            sslContext.init(null, null, new java.security.SecureRandom());
            SSLContext.setDefault(sslContext);

            // Set the truststore if needed
            System.setProperty("javax.net.ssl.trustStore", "/home/hieplp/Projects/airdrop/telegram-bot/matchquest-service/src/main/resources/truststore.jks");
            System.setProperty("javax.net.ssl.trustStorePassword", "123456");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
//        configureSSL();
        final var launcher = new Application();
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
}
