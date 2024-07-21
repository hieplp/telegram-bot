package dev.hieplp.telegram.bot.payload.gameprofile;

import dev.hieplp.telegram.bot.entity.GameProfileEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.BeanUtils;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommonGameProfileRes {

    private String gameId;
    private String profileId;
    private String queryId;

    public CommonGameProfileRes(GameProfileEntity entity) {
        BeanUtils.copyProperties(entity, this);
    }

    public static List<CommonGameProfileRes> from(List<GameProfileEntity> entities) {
        return entities.stream().map(CommonGameProfileRes::new).toList();
    }

}
