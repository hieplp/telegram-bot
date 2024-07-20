package dev.hieplp.telegram.bot.entity;

import dev.hieplp.telegram.bot.common.audit.AbstractAuditEntity;
import dev.hieplp.telegram.bot.common.enums.proxy.ProxyLocation;
import dev.hieplp.telegram.bot.common.enums.proxy.ProxyStatus;
import dev.hieplp.telegram.bot.common.enums.proxy.ProxyType;
import jakarta.persistence.*;
import lombok.*;

import java.sql.Timestamp;
import java.util.List;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "tb_proxy")
public class ProxyEntity extends AbstractAuditEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "proxy_id")
    private String proxyId;

    @Column(name = "host")
    private String host;

    @Column(name = "port")
    private Integer port;

    @Column(name = "username")
    private String username;

    @Column(name = "password")
    private String password;

    @Column(name = "type")
    @Enumerated(EnumType.STRING)
    private ProxyType type;

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private ProxyStatus status;

    @Column(name = "expired_at")
    private Timestamp expiredAt;

    @Column(name = "location")
    @Enumerated(EnumType.STRING)
    private ProxyLocation location;

    @ManyToOne
    @JoinColumn(name = "shop_id")
    private ShopEntity shop;

    @OneToMany(mappedBy = "proxy")
    private List<ProfileEntity> profiles;
}
