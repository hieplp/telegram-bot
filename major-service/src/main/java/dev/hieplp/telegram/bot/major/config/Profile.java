package dev.hieplp.telegram.bot.major.config;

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

    private Long nextCheckinAt = 0L;

    private Long nextTaskAt = 0L;

    private Long nextHoldCoinAt = 0L;

    private Long nextSpinRouletteAt = 0L;

    private Long nextSwipeCoinAt = 0L;

    private Long nextPuzzleDurovAt = 0L;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public Profile(BaseProfile profile) {
        super(profile);
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    @JsonIgnore
    public Boolean canCheckin() {
        return System.currentTimeMillis() >= nextCheckinAt;
    }

    @JsonIgnore
    public Boolean canNotCheckin() {
        return !canCheckin();
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @JsonIgnore
    public Boolean canClaimTask() {
        return System.currentTimeMillis() >= nextTaskAt;
    }

    @JsonIgnore
    public Boolean canNotClaimTask() {
        return !canClaimTask();
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @JsonIgnore
    public Boolean canHoldCoin() {
        return System.currentTimeMillis() >= nextHoldCoinAt;
    }

    @JsonIgnore
    public Boolean canNotHoldCoin() {
        return !canHoldCoin();
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @JsonIgnore
    public Boolean canSpinRoulette() {
        return System.currentTimeMillis() >= nextSpinRouletteAt;
    }

    @JsonIgnore
    public Boolean canNotSpinRoulette() {
        return !canSpinRoulette();
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @JsonIgnore
    public Boolean canSwipeCoin() {
        return System.currentTimeMillis() >= nextSwipeCoinAt;
    }

    @JsonIgnore
    public Boolean canNotSwipeCoin() {
        return !canSwipeCoin();
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @JsonIgnore
    public Boolean canPuzzleDurov() {
        return System.currentTimeMillis() >= nextPuzzleDurovAt;
    }

    @JsonIgnore
    public Boolean canNotPuzzleDurov() {
        return !canPuzzleDurov();
    }

}
