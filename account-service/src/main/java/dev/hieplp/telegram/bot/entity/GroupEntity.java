package dev.hieplp.telegram.bot.entity;

import dev.hieplp.telegram.bot.common.audit.AbstractAuditEntity;
import dev.hieplp.telegram.bot.common.enums.group.GroupStatus;
import dev.hieplp.telegram.bot.common.enums.group.GroupType;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "tb_group")
@ToString(callSuper = true)
public class GroupEntity extends AbstractAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "group_id")
    private String groupId;

    @Column(name = "name")
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @OneToMany(mappedBy = "group")
    @ToString.Exclude
    private List<ProfileEntity> profiles;

    @Column(name = "type")
    @Enumerated(EnumType.STRING)
    private GroupType type;

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private GroupStatus status;

}
