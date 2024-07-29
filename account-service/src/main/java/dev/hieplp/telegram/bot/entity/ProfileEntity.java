package dev.hieplp.telegram.bot.entity;

import dev.hieplp.telegram.bot.common.audit.AbstractAuditEntity;
import dev.hieplp.telegram.bot.common.enums.profile.ProfileLocation;
import dev.hieplp.telegram.bot.common.enums.profile.ProfileStatus;
import dev.hieplp.telegram.bot.common.enums.profile.ProfileType;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "tb_profile")
public class ProfileEntity extends AbstractAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "profile_id")
    private String profileId;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "status")
    private ProfileStatus status;

    @Column(name = "type")
    private ProfileType type;

    @Column(name = "location")
    @Enumerated(EnumType.STRING)
    private ProfileLocation location;

    @ManyToOne
    @JoinColumn(name = "shop_id")
    private ShopEntity shop;

    @ManyToOne
    @JoinColumn(name = "proxy_id")
    private ProxyEntity proxy;

    @ManyToOne
    @JoinColumn(name = "group_id")
    private GroupEntity group;

    @OneToMany(mappedBy = "profile")
    @ToString.Exclude
    private List<GameProfileEntity> games;

    @Column(name = "fa2_code")
    private String fa2Code;

}
