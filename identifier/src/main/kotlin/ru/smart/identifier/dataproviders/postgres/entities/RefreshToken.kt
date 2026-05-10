package ru.smart.identifier.dataproviders.postgres.entities

import ru.smart.common.domain.dataproviders.postgres.entities.AbstractEntity
import java.sql.Timestamp
import javax.persistence.*
import javax.validation.constraints.NotNull
import javax.validation.constraints.Size

@Entity
@Table(name = "smart_refresh_tokens")
data class RefreshToken (

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "refresh_tokens_token_id_seq")
    @SequenceGenerator(name = "refresh_tokens_token_id_seq", sequenceName = "smart_refresh_tokens_token_id_seq", allocationSize = 1)
    @Column(name = "token_id")
    val tokenId: Long = 0,

    @Column
    @Size(max = 600)
    @NotNull
    val token: String,

    @ManyToOne
    @JoinColumn(name = "user_uuid")
    val user: SmartUser,

    @Column(name = "is_expired")
    var isExpired: Boolean = false,

    @Column(name = "expired_at")
    val expiredAt: Timestamp? = null,

    @OneToMany
    @JvmSuppressWildcards
    val accessTokens: Set<AccessToken>? = null

): AbstractEntity()
