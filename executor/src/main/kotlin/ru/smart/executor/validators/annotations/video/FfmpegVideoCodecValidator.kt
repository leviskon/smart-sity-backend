package ru.smart.executor.validators.annotations.video

import org.springframework.stereotype.Component
import java.nio.file.Path
import org.bytedeco.ffmpeg.avformat.AVStream
import org.bytedeco.ffmpeg.global.avcodec.*
import org.bytedeco.ffmpeg.global.avformat.*
import org.bytedeco.ffmpeg.global.avutil.*
import org.bytedeco.ffmpeg.avutil.AVDictionary
import ru.smart.common.SmartBadRequestException
import ru.smart.common.TranslationService

@Component
class FfmpegVideoCodecValidator(
    private val translationService: TranslationService
) : VideoCodecValidator {

    private companion object {
        const val FFMPEG_NO_CONTEXT = "validation.video.ffmpeg.no_context"
        const val OPEN_FAILED = "validation.video.open_failed"
        const val STREAM_INFO_FAILED = "validation.video.stream_info_failed"
        const val CODEC_UNSUPPORTED = "validation.video.codec_unsupported"
        const val VIDEO_STREAM_NOT_FOUND = "validation.video.stream_not_found"
    }

    private val allowedVideoCodecs = setOf(
        AV_CODEC_ID_H264,
        AV_CODEC_ID_VP8,
        AV_CODEC_ID_VP9,
    )

    override fun assertVideoCodec(file: Path) {
        avformat_network_init()
        val ctx = avformat_alloc_context() ?:
            throw SmartBadRequestException(translationService.translate(FFMPEG_NO_CONTEXT))

        if (avformat_open_input(ctx, file.toString(), null, null) < 0)
            throw SmartBadRequestException(translationService.translate(OPEN_FAILED))

        try {
            if (avformat_find_stream_info(ctx, null as AVDictionary?) < 0)
                throw SmartBadRequestException(translationService.translate(STREAM_INFO_FAILED))

            val n = ctx.nb_streams()
            for (i in 0 until n) {
                val s: AVStream = ctx.streams(i)
                val par = s.codecpar()
                val codec = par.codec_id()
                val videoType = par.codec_type()

                if (videoType == AVMEDIA_TYPE_VIDEO) {
                    if (codec !in allowedVideoCodecs)
                        throw SmartBadRequestException(translationService.translate(CODEC_UNSUPPORTED))

                    return
                }
            }
            throw SmartBadRequestException(translationService.translate(VIDEO_STREAM_NOT_FOUND))
        } finally {
            avformat_close_input(ctx)
        }
    }
}