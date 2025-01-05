package dev.hieplp.telegram.bot.uxuy.common.model;

import dev.hieplp.telegram.bot.common.model.BaseProfile;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class Profile extends BaseProfile {

    private long nextFarming;

    public Profile(BaseProfile baseProfile) {
        super(baseProfile);
    }
}
