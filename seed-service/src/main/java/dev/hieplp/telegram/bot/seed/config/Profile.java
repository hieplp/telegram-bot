package dev.hieplp.telegram.bot.seed.config;

import com.fasterxml.jackson.annotation.JsonIgnore;
import dev.hieplp.telegram.bot.common.model.BaseProfile;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.Map;

@EqualsAndHashCode(callSuper = true)
@Data
@Accessors(chain = true)
@ToString(callSuper = true)
public class Profile extends BaseProfile {

    private String moonbergId;

    private Long points = 0L;

    private Long nextClaimAt = 0L;

    private Long nextCheckinAt = 0L;

    private Long nextStreakCheckinAt = 0L;

    private Map<String, Integer> upgradeMap;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @JsonIgnore
    public Boolean canClaim() {
        return System.currentTimeMillis() >= nextClaimAt;
    }

    @JsonIgnore
    public Boolean cannotClaim() {
        return !canClaim();
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @JsonIgnore
    public Boolean canCheckin() {
        return System.currentTimeMillis() >= nextCheckinAt;
    }

    @JsonIgnore
    public Boolean cannotCheckin() {
        return !canCheckin();
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @JsonIgnore
    public Boolean canStreakCheckin() {
        return System.currentTimeMillis() >= nextStreakCheckinAt;
    }

    @JsonIgnore
    public Boolean cannotStreakCheckin() {
        return !canStreakCheckin();
    }

}
