package ru.smart.filestorage.entities

data class FileApiModel(
    val fileContent: ByteArray,
    val filePath: String,
    val fileKey:String
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as FileApiModel

        if (!fileContent.contentEquals(other.fileContent)) return false
        if (filePath != other.filePath) return false
        if (fileKey != other.fileKey) return false

        return true
    }

    override fun hashCode(): Int {
        var result = fileContent.contentHashCode()
        result = 31 * result + filePath.hashCode()
        result = 31 * result + fileKey.hashCode()
        return result
    }
}