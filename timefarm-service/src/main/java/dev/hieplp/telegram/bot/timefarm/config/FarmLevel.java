package dev.hieplp.telegram.bot.timefarm.config;

import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FarmLevel {

    private Integer level;
    private Long price;

    public FarmLevel(JsonObject jsonObject) {
        this.level = Integer.valueOf(jsonObject.getString("level", "0"));
        this.price = jsonObject.getLong("price");
    }

    public static List<FarmLevel> toList(JsonArray array) {
        return array.stream()
                .map(JsonObject.class::cast)
                .map(FarmLevel::new)
                .toList();
    }
}
