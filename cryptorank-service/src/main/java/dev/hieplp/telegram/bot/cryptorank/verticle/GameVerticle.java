package dev.hieplp.telegram.bot.cryptorank.verticle;

import com.google.inject.Guice;
import com.google.inject.Inject;
import com.google.inject.Injector;
import dev.hieplp.telegram.bot.common.consumer.ApiConsumer;
import dev.hieplp.telegram.bot.cryptorank.common.enums.EventEnum;
import dev.hieplp.telegram.bot.cryptorank.common.model.Config;
import dev.hieplp.telegram.bot.cryptorank.config.ConfigModule;
import dev.hieplp.telegram.bot.cryptorank.consumer.Consumer;
import dev.hieplp.telegram.bot.cryptorank.producer.Producer;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.Promise;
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

        // Initialize API consumer
        var apiConsumer = injector.getInstance(ApiConsumer.class);
        apiConsumer
                .initRouter(config, EventEnum.REGISTER.getName())
                .start();

        startPromise.complete();
        log.info("Game verticle started successfully");
    }
}
