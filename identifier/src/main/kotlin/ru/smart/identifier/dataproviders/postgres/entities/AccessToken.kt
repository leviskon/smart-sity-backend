package ru.smart.identifier.dataproviders.postgres.entities

import ru.smart.common.domain.dataproviders.postgres.entities.AbstractEntity
import java.sql.Timestamp
import javax.persistence.*
import javax.validation.constraints.NotNull
import javax.validation.constraints.Size

@Entity
@Table(name = "smart_access_tokens")
data class AccessToken (

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "access_tokens_token_id_seq")
    @SequenceGenerator(name = "access_tokens_token_id_seq", sequenceName = "smart_access_tokens_token_id_seq", allocationSize = 1)
    @Column(name = "token_id")
    val tokenId: Long,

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
    val expiredAt: Timestamp,

    @ManyToOne
    @JoinColumn(name = "refresh_token_id")
    val refreshToken: RefreshToken

): AbstractEntity()
