package dev.hieplp.telegram.bot.notpixel.handle;

import io.vertx.core.eventbus.Message;

public interface NotPixelHandler {

    void handleRegister(Message<String> msg);

    void handleMine(Message<String> msg);

    void handleClaim(Message<String> msg);

    void handleClaimTasks(Message<String> msg);
}
