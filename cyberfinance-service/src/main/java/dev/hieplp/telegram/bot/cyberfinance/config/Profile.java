package dev.hieplp.telegram.bot.cyberfinance.config;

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

    private Long nextClaimAt = 0L;

    private Long nextTaskAt = 0L;

    private Long nextAdsAt = 0L;

    private Long balance = 0L;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    @JsonIgnore
    public Boolean canClaim() {
        return System.currentTimeMillis() >= nextClaimAt;
    }

    @JsonIgnore
    public Boolean canNotClaim() {
        return !canClaim();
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
    public Boolean canWatchAds() {
        return System.currentTimeMillis() >= nextAdsAt;
    }

    @JsonIgnore
    public Boolean canNotWatchAds() {
        return !canWatchAds();
    }

}
