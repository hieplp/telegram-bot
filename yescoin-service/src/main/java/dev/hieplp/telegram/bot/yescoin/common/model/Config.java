package dev.hieplp.telegram.bot.yescoin.common.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import dev.hieplp.telegram.bot.common.model.CommonConfig;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class Config extends CommonConfig {
    private int claimOfflineDuration;
    private ClaimCoinsConfig claimCoinsConfig;
}