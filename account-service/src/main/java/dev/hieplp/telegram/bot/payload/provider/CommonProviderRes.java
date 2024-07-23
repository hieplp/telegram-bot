package dev.hieplp.telegram.bot.payload.provider;

import dev.hieplp.telegram.bot.common.enums.provider.ProviderStatus;
import dev.hieplp.telegram.bot.common.enums.provider.ProviderType;
import dev.hieplp.telegram.bot.entity.ProviderEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.BeanUtils;

import java.sql.Timestamp;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommonProviderRes {
    private String providerId;
    private String name;
    private String link;
    private String description;
    private ProviderType type;
    private ProviderStatus status;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public CommonProviderRes(ProviderEntity entity) {
        BeanUtils.copyProperties(entity, this);
    }

    public static List<CommonProviderRes> from(List<ProviderEntity> entities) {
        return entities.stream().map(CommonProviderRes::new).toList();
    }
}
