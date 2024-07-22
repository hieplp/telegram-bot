package dev.hieplp.telegram.bot.payload.gameprofile;

public record SaveGameProfileReq(
        String profileId,
        String queryId
) {
}
