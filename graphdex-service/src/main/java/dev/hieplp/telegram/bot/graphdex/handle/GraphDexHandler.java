package dev.hieplp.telegram.bot.graphdex.handle;

import io.vertx.core.eventbus.Message;

public interface GraphDexHandler {

    void handleRegister(Message<String> msg);

    void handleClaim(Message<String> msg);

    void handleClaimTasks(Message<String> msg);
}
