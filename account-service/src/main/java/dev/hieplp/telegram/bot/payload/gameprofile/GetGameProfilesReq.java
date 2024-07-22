package dev.hieplp.telegram.bot.payload.gameprofile;

import dev.hieplp.telegram.bot.payload.profile.GetProfilesReq;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class GetGameProfilesReq extends GetProfilesReq {
}
