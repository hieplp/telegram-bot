package dev.hieplp.telegram.bot.pixel.config;

import com.fasterxml.jackson.annotation.JsonIgnore;
import dev.hieplp.telegram.bot.common.model.BaseProfile;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

@EqualsAndHashCode(callSuper = true)
@Data
@Accessors(chain = true)
@ToString(callSuper = true)
public class Profile extends BaseProfile {

    private String secret;

    private String userId;

    private String username;

    private Long nextMiningClaimedAt = 0L;

    private Long nextCheckinAt = 0L;

    private Long nextDailyComboAt = 0L;

    private Long clicksCount = 0L;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    @JsonIgnore
    public Boolean canClaimMining() {
        return System.currentTimeMillis() > nextMiningClaimedAt;
    }

    @JsonIgnore
    public Boolean canNotClaimMining() {
        return !canClaimMining();
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    @JsonIgnore
    public Boolean canCheckin() {
        return System.currentTimeMillis() > nextCheckinAt;
    }

    @JsonIgnore
    public Boolean canNotCheckin() {
        return !canCheckin();
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    @JsonIgnore
    public Boolean canDailyCombo() {
        return System.currentTimeMillis() > nextDailyComboAt;
    }

    @JsonIgnore
    public Boolean canNotDailyCombo() {
        return !canDailyCombo();
    }
}
