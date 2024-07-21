package dev.hieplp.telegram.bot.entity;

import dev.hieplp.telegram.bot.entity.id.GameProfileId;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "tb_game_profile")
@ToString(callSuper = true)
@IdClass(GameProfileId.class)
public class GameProfileEntity {

//    @Id
//    @Column(name = "profile_id")
//    private String profileId;
//
//    @Id
//    @Column(name = "game_id")
//    private String gameId;

    @Column(name = "query_id")
    private String queryId;

    @Id
    @ManyToOne
    @JoinColumn(name = "game_id")
    private GameEntity game;

    @Id
    @ManyToOne
    @JoinColumn(name = "profile_id")
    private ProfileEntity profile;
}
