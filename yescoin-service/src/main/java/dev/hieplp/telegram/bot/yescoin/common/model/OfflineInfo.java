package dev.hieplp.telegram.bot.yescoin.common.model;

import lombok.Data;

@Data
public class OfflineInfo {
    private boolean botEnabled;
    private String transactionId;
    private int claimType;
}
