package dev.hieplp.telegram.bot.common.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BaseConfig {
    private List<BaseProfile> profiles;
}
