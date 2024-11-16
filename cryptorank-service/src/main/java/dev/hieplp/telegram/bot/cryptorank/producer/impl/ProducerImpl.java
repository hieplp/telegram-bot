package dev.hieplp.telegram.bot.cryptorank.producer.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.cryptorank.common.enums.EventEnum;
import dev.hieplp.telegram.bot.cryptorank.common.model.Config;
import dev.hieplp.telegram.bot.cryptorank.producer.GameProducer;
import dev.hieplp.telegram.bot.cryptorank.producer.Producer;
import dev.hieplp.telegram.bot.cryptorank.producer.ProfileProducer;
import io.vertx.core.Vertx;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor(onConstructor = @__({@Inject}))
public class ProducerImpl implements Producer {

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Private fields
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private final Vertx vertx;

    private final Config config;

    private final GameProducer gameProducer;

    private final ProfileProducer profileProducer;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Methods
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void init() {
        log.info("Init producer");
        var eb = vertx.eventBus();
        eb.request(EventEnum.REGISTER.getName(), config.getGameId())
                .onSuccess(message -> {
                    gameProducer.init(eb);
                    profileProducer.init(eb);
                    log.info("Init producer successfully");
                })
                .onFailure(err -> log.error("Failed to init producer", err));
    }
}
