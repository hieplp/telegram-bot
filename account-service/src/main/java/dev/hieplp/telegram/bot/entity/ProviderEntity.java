package dev.hieplp.telegram.bot.entity;

import dev.hieplp.telegram.bot.common.audit.AbstractAuditEntity;
import dev.hieplp.telegram.bot.common.enums.provider.ProviderStatus;
import dev.hieplp.telegram.bot.common.enums.provider.ProviderType;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "tb_provider")
@ToString(callSuper = true)
public class ProviderEntity extends AbstractAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "provider_id")
    private String providerId;

    @Column(name = "name")
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "link", columnDefinition = "TEXT")
    private String link;

    @Column(name = "type")
    @Enumerated(EnumType.STRING)
    private ProviderType type;

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private ProviderStatus status;

    @OneToMany(mappedBy = "provider")
    @ToString.Exclude
    private List<ShopEntity> shops;
}
