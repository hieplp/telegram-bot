package dev.hieplp.telegram.bot.common.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.vertx.core.json.JsonObject;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class CexpProfile extends CommonProfile {
    private Long devAuthData = 0L;
    private Long farmEndedAt = 0L;
    private Integer availableTaps = 0;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    private Long nextClaimTaskAt = 0L;
    private Boolean claimTasks = false;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    @JsonIgnore
    private JsonObject tasks;

    @JsonIgnore
    public Boolean isFarmEnded() {
        return System.currentTimeMillis() > farmEndedAt;
    }
}
