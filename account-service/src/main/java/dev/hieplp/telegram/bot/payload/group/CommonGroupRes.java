package dev.hieplp.telegram.bot.payload.group;

import dev.hieplp.telegram.bot.common.enums.group.GroupStatus;
import dev.hieplp.telegram.bot.common.enums.group.GroupType;
import dev.hieplp.telegram.bot.entity.GroupEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.BeanUtils;

import java.sql.Timestamp;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommonGroupRes {

    private String groupId;
    private String name;
    private String description;
    private GroupType type;
    private GroupStatus status;
    private Timestamp createdAt;

    public CommonGroupRes(GroupEntity entity) {
        BeanUtils.copyProperties(entity, this);
    }

    public static List<CommonGroupRes> from(List<GroupEntity> entities) {
        return entities.stream().map(CommonGroupRes::new).toList();
    }
}
