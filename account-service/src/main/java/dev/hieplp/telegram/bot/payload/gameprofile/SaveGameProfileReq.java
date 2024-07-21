package dev.hieplp.telegram.bot.payload.gameprofile;

public record SaveGameProfileReq(
        String gameId,
        String profileId,
        String queryId
) {
}
