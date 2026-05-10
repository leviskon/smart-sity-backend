package ru.smart.identifier.dataproviders.postgres.entities

import ru.smart.common.domain.dataproviders.postgres.entities.AbstractEntity
import java.sql.Timestamp
import javax.persistence.*
import javax.validation.constraints.NotNull
import javax.validation.constraints.Size

@Entity
@Table(name = "smart_reset_password_tokens")
data class ResetPasswordToken (

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "reset_password_tokens_token_id_seq")
    @SequenceGenerator(name = "reset_password_tokens_token_id_seq", sequenceName = "smart_reset_password_tokens_token_id_seq", allocationSize = 1)
    @Column(name = "token_id")
    val tokenId: Long = 0,

    @Column
    @Size(max = 600)
    @NotNull
    val token: String,

    @Column
    @Size(max = 512)
    @NotNull
    val userEmail: String?,

    @Column
    @Size(max = 512)
    val newEmail: String? = null,

    @Column
    @Size(max = 30)
    @NotNull
    val userPhone: String?,

    @Column
    @Size(max = 5)
    @NotNull
    val userSms: String?,

    @Column(name = "is_expired")
    var isExpired: Boolean = false,

    @Column(name = "expired_at")
    val expiredAt: Timestamp

): AbstractEntity()
