package ru.smart.executor.validators.annotations.video

import java.nio.file.Path

interface VideoCodecValidator {
    fun assertVideoCodec(file: Path)
}