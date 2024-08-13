package dev.hieplp.telegram.bot.payload.game;

import dev.hieplp.telegram.bot.common.enums.game.GameStatus;
import dev.hieplp.telegram.bot.common.enums.game.GameType;
import dev.hieplp.telegram.bot.common.enums.game.QueryIdType;
import dev.hieplp.telegram.bot.common.utils.JsonUtils;
import dev.hieplp.telegram.bot.entity.GameEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.BeanUtils;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CommonGameRes {

    private String gameId;
    private String name;
    private String description;
    private String refLink;
    private GameType type;
    private GameStatus status;
    private Long durationInSecs;
    private Map<String, Object> additionalInfo;
    private Timestamp createdAt;
    private String fileConfigName;

    private String botPeer;
    private String botUrl;
    private String botRef;

    private QueryIdType queryIdType;

    public CommonGameRes(GameEntity entity) {
        BeanUtils.copyProperties(entity, this);
        if (Objects.nonNull(entity.getAdditionalInfo())) {
            this.additionalInfo = JsonUtils.toMap(entity.getAdditionalInfo());
        }
    }

    public static List<CommonGameRes> from(List<GameEntity> entities) {
        return entities.stream().map(CommonGameRes::new).toList();
    }
}
