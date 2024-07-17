package dev.hieplp.telegram.bot.entity;

import dev.hieplp.telegram.bot.common.audit.AbstractAuditEntity;
import dev.hieplp.telegram.bot.common.enums.shop.ShopStatus;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "tb_shop")
public class ShopEntity extends AbstractAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "shop_id")
    private String shopId;

    @Column(name = "name")
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "link", columnDefinition = "TEXT")
    private String link;

    @Column(name = "status")
    private ShopStatus status;

    @OneToMany(mappedBy = "shop")
    @ToString.Exclude
    private List<ProfileEntity> profiles;

    @OneToMany(mappedBy = "shop")
    @ToString.Exclude
    private List<ProxyEntity> proxies;

    @ManyToOne
    @JoinColumn(name = "provider_id")
    private ProviderEntity provider;

}
