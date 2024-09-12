package dev.hieplp.telegram.bot.timefarm.config;

import io.vertx.core.json.JsonObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Task {
    private String id;
    private String type;
    private String title;
    private String status;

    public Task(JsonObject jsonObject) {
        this.id = jsonObject.getString("id");
        this.type = jsonObject.getString("type");
        this.title = jsonObject.getString("title");
        //
        var submission = jsonObject.getJsonObject("submission", new JsonObject());
        this.status = submission.getString("status", "PENDING");
    }
}
