package dev.hieplp.telegram.bot.ageofmars.config;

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

    private Long nextCheckinAt = 0L;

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
    public Boolean canCheckin() {
        return System.currentTimeMillis() >= nextCheckinAt;
    }

    @JsonIgnore
    public Boolean canNotCheckin() {
        return !canCheckin();
    }
}
