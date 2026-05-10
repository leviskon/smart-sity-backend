package ru.smart.filestorage.dataproviders.postgres.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository
import org.springframework.data.repository.query.Param
import ru.smart.filestorage.dataproviders.postgres.entities.FileS3
import java.util.*

interface FileS3Repository : CrudRepository<FileS3, UUID>, JpaSpecificationExecutor<FileS3> {

    fun findAll(page: Pageable): Page<FileS3>

    fun findByFileUUIDAndDeletedFalse(fileUUID: UUID) : Optional<FileS3>

    fun findAllByDeletedFalseOrderByCreatedDesc(page: Pageable): Page<FileS3>

    fun findAllByDeletedTrueOrderByCreatedDesc(page: Pageable): Page<FileS3>

    @Query("SELECT * FROM mobile_file_s3 WHERE LOWER(file_name) LIKE %:value%", nativeQuery = true)
    fun searchByFileName(@Param("value") value: String): List<FileS3>

    @Query("""
        SELECT f
        FROM FileS3 f
        WHERE f.fileUUID IN :fileUUIDs AND f.deleted = false
    """)
    fun findAllByFileUUIDs(fileUUIDs: List<UUID>) : List<FileS3>

}
