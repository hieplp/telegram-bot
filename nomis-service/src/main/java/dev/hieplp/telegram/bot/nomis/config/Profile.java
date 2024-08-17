package dev.hieplp.telegram.bot.nomis.config;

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

    private String nomisId;

    private Long tgUserId;
    private String tgUsername;

    private Long nextFarmClaimedAt = 0L;

    private Long nextClickClaimedAt = 0L;

    private Long nextLotteryClaimedAt = 0L;

    private Long nextBananaSwappedAt = 0L;

    private Long nextClaimedAt = 0L;

    private Long nextCheckinAt = 0L;

    private Integer playPasses = 0;

    private Integer availableTaps = 0;

    private String devAuthData;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @JsonIgnore
    public Boolean canClaimFarm() {
        return System.currentTimeMillis() > nextFarmClaimedAt;
    }

    @JsonIgnore
    public Boolean canNotClaimFarm() {
        return !canClaimFarm();
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @JsonIgnore
    public Boolean canClaimClick() {
        return System.currentTimeMillis() > nextClickClaimedAt;
    }

    @JsonIgnore
    public Boolean canNotClaimClick() {
        return !canClaimClick();
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @JsonIgnore
    public Boolean canClaimLottery() {
        return System.currentTimeMillis() > nextLotteryClaimedAt;
    }

    @JsonIgnore
    public Boolean canNotClaimLottery() {
        return !canClaimLottery();
    }
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @JsonIgnore
    public Boolean canSwapBanana() {
        return System.currentTimeMillis() > nextBananaSwappedAt;
    }

    @JsonIgnore
    public Boolean canNotSwapBanana() {
        return !canSwapBanana();
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    @JsonIgnore
    public Boolean canClaim() {
        return System.currentTimeMillis() > nextClaimedAt;
    }

    @JsonIgnore
    public Boolean canNotClaim() {
        return !canClaim();
    }

    @JsonIgnore
    public Boolean farmingStarted() {
        return nextCheckinAt > 0;
    }

    @JsonIgnore
    public Boolean farmingNotStarted() {
        return !farmingStarted();
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @JsonIgnore
    public Boolean canClaimTaps() {
        return availableTaps > 0;
    }

    @JsonIgnore
    public Boolean canNotClaimTaps() {
        return !canClaimTaps();
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public Boolean canCheckin() {
        return System.currentTimeMillis() > nextCheckinAt;
    }

    public Boolean canNotCheckin() {
        return !canCheckin();
    }

}
