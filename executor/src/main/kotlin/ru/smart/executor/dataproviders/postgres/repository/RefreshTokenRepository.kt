package ru.smart.executor.dataproviders.postgres.repository

import org.springframework.data.repository.CrudRepository
import ru.smart.executor.dataproviders.postgres.entities.RefreshToken
import java.util.*

interface RefreshTokenRepository : CrudRepository<RefreshToken, Long> {

    fun findByToken(token: String): RefreshToken?

    fun findAllByUser_UserUUID(userUUID: UUID): List<RefreshToken>

}
