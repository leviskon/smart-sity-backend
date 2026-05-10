package ru.smart.filestorage.dataproviders.postgres.entities

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import ru.smart.common.domain.dataproviders.postgres.entities.AbstractEntity
import java.util.*
import javax.persistence.Column
import javax.persistence.Entity
import javax.persistence.Id
import javax.persistence.Table
import javax.validation.constraints.NotNull
import javax.validation.constraints.Size

@Entity
@Table(name = "smart_file_s3")
@JsonIgnoreProperties(ignoreUnknown = true)
data class FileS3(

    @Id
    @Column(name = "file_uuid", unique = true)
    @NotNull
    val fileUUID: UUID,

    @Column(name = "file_name")
    @NotNull
    @Size(max = 255)
    var fileName: String,

    @Column(name = "file_extension")
    @NotNull
    @Size(max = 255)
    var fileExtension: String,

    @Column(name = "file_type")
    @NotNull
    @Size(max = 255)
    var fileType: String,

    @Column(name = "file_path")
    @Size(max = 1024)
    var filePath: String,

    @Column(name = "created_by")
    val createdBy: String,

    @Column(name = "updated_by")
    var updatedBy: String,

    @Column(name = "deleted")
    var deleted: Boolean = false

): AbstractEntity()
