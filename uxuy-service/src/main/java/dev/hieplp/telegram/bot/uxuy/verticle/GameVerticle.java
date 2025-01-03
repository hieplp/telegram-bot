package dev.hieplp.telegram.bot.uxuy.verticle;

import com.google.inject.Guice;
import com.google.inject.Inject;
import com.google.inject.Injector;
import dev.hieplp.telegram.bot.common.consumer.ApiConsumer;
import dev.hieplp.telegram.bot.uxuy.common.enums.EventEnum;
import dev.hieplp.telegram.bot.uxuy.common.model.Config;
import dev.hieplp.telegram.bot.uxuy.config.ConfigModule;
import dev.hieplp.telegram.bot.uxuy.consumer.Consumer;
import dev.hieplp.telegram.bot.uxuy.producer.Producer;
import dev.hieplp.telegram.bot.uxuy.producer.ProfileProducer;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.Promise;
import io.vertx.core.http.HttpMethod;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor(onConstructor = @__({@Inject}))
public class GameVerticle extends AbstractVerticle {

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Static fields
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public static Injector injector;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Lifecycle
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void start(Promise<Void> startPromise) {
        log.info("Starting game verticle...");

        // Load config then convert to Config object
        var config = config().mapTo(Config.class);

        // Create Guice injector
        injector = Guice.createInjector(new ConfigModule(this.vertx, config));

        // Initialize consumer
        var consumer = injector.getInstance(Consumer.class);
        consumer.init();

        // Initialize producer
        var producer = injector.getInstance(Producer.class);
        producer.init();

        // Initialize API producer
        var profileProducer = injector.getInstance(ProfileProducer.class);

        // Initialize API consumer
        var apiConsumer = injector.getInstance(ApiConsumer.class);
        apiConsumer
                .initRouter(config, EventEnum.REGISTER.getName())
                .addRoute(HttpMethod.POST, "/profile", profileProducer::update)
                .start();

        startPromise.complete();
        log.info("Game verticle started successfully");
    }
}
