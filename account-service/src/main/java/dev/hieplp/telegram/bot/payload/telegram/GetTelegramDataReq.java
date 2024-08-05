package dev.hieplp.telegram.bot.payload.telegram;

import dev.hieplp.telegram.bot.common.enums.game.QueryIdType;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class GetTelegramDataReq {
    private String phone;
    private String botPeer;
    private String botUrl;
    private String botRef;
    private String proxyHost;
    private int proxyPort;
    private String proxyUser;
    private String proxyPassword;
    private QueryIdType queryIdType;
}
