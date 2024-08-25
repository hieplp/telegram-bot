package dev.hieplp.telegram.bot.ageofmars.config;

import dev.hieplp.telegram.bot.ageofmars.util.AgeOfMarsUtil;
import io.vertx.core.json.JsonObject;
import lombok.Data;

@Data
public class CollectorInfo {
    private String id;
    private String name;
    private Integer level;
    private Long nextEnergy = 0L;

    public CollectorInfo(JsonObject js) {
        this.id = js.getString("id");
        this.name = js.getString("name");
        this.level = js.getInteger("level");
        this.nextEnergy = AgeOfMarsUtil.getNextEnergy(js);
    }
}
