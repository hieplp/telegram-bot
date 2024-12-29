package dev.hieplp.telegram.bot.etherdrop.common.model;

import io.vertx.core.json.JsonObject;
import lombok.Data;

import java.util.List;

@Data
public class Task {

    private String id;
    private String name;
    private List<Quest> quests;

    public Task(JsonObject js) {
        this.id = js.getString("id");
        this.name = js.getString("name");
        // Quests
        var questsJson = js.getJsonArray("quests");
        this.quests = questsJson.stream()
                .map(JsonObject.class::cast)
                .map(Quest::new)
                .toList();
    }

}
