package dev.hieplp.telegram.bot.payload.gameprofile;

import com.fasterxml.jackson.annotation.JsonIgnore;
import dev.hieplp.telegram.bot.entity.GameEntity;
import dev.hieplp.telegram.bot.entity.GameProfileEntity;
import dev.hieplp.telegram.bot.entity.ProfileEntity;
import dev.hieplp.telegram.bot.payload.game.CommonGameRes;
import dev.hieplp.telegram.bot.payload.profile.CommonProfileRes;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.BeanUtils;

import java.sql.Timestamp;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommonGameProfileRes {

    private CommonGameRes game;
    private CommonProfileRes profile;
    private String queryId;
    private Timestamp lastModifiedAt;

    public CommonGameProfileRes(GameProfileEntity entity) {
        BeanUtils.copyProperties(entity, this);
    }

    public CommonGameProfileRes(GameEntity gameEntity, ProfileEntity profileEntity) {
        this.game = new CommonGameRes(gameEntity);
        this.profile = new CommonProfileRes(profileEntity);
    }

    public CommonGameProfileRes(ProfileEntity profileEntity) {
        this.profile = new CommonProfileRes(profileEntity);
    }

    public static List<CommonGameProfileRes> from(List<GameProfileEntity> entities) {
        return entities.stream().map(CommonGameProfileRes::new).toList();
    }

    @JsonIgnore
    public String getProfileId() {
        return profile.getProfileId();
    }

}
