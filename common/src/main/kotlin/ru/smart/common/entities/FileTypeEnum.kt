package ru.smart.common.entities

enum class FileTypeEnum(val value: String) {

    MP4("mp4"),
    AVI("avi"),
    MKV("mkv"),
    MOV("mov"),
    WMV("wmv"),
    FLV("flv"),
    WEBM("webm"),
    M4V("m4v"),
    MPG("mpg"),
    MPEG("mpeg"),
    JPEG("jpeg"),
    PNG("png");

    override fun toString(): String {
        return value.lowercase()
    }

    fun isVideoType(): Boolean {
        return when (this) {
            MP4, WEBM, M4V -> true
            else -> false
        }
    }

    fun isImageType(): Boolean {
        return when (this) {
            JPEG, PNG -> true
            else -> false
        }
    }

    companion object {
        fun getVideos(): Array<String> {
            return values().filter { it.isVideoType() }.map { it.value }.toTypedArray()
        }

        fun getImages(): Array<String> {
            return values().filter { it.isImageType() }.map { it.value }.toTypedArray()
        }
    }

}