package dev.hieplp.telegram.bot.entity;

import dev.hieplp.telegram.bot.common.audit.AbstractAuditEntity;
import dev.hieplp.telegram.bot.common.enums.game.GameStatus;
import dev.hieplp.telegram.bot.common.enums.game.GameType;
import dev.hieplp.telegram.bot.common.enums.game.QueryIdType;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "tb_game")
@ToString(callSuper = true)
public class GameEntity extends AbstractAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "game_id")
    private String gameId;

    @Column(name = "name")
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "ref_link", columnDefinition = "TEXT")
    private String refLink;

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private GameStatus status;

    @Column(name = "type")
    @Enumerated(EnumType.STRING)
    private GameType type;

    @Column(name = "duration_in_secs")
    private Long durationInSecs;

    @Column(name = "additional_info", columnDefinition = "TEXT")
    private String additionalInfo;

    @Column(name = "file_config_name")
    private String fileConfigName;

    @Column(name = "bot_peer")
    private String botPeer;

    @Column(name = "bot_url")
    private String botUrl;

    @Column(name = "bot_ref")
    private String botRef;

    @Column(name = "query_id_type")
    @Enumerated(EnumType.STRING)
    private QueryIdType queryIdType;

    @OneToMany(mappedBy = "game")
    @ToString.Exclude
    private List<GameProfileEntity> profiles;

}
