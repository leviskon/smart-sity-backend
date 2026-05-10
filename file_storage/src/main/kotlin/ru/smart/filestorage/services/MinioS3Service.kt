package ru.smart.filestorage.services

import io.minio.*
import io.minio.errors.MinioException
import io.minio.messages.DeleteError
import io.minio.messages.DeleteObject
import org.apache.logging.log4j.LogManager
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import ru.smart.common.SmartInternalErrorException
import ru.smart.common.TranslationService
import ru.smart.common.rpc.toCauseInfo
import ru.smart.filestorage.entities.FileApiModel
import ru.smart.filestorage.entities.FileChunkApiModel
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException

@Service
class MinioS3Service(
    val translationService: TranslationService,
) {

    private val LOG = LogManager.getLogger(this::class.java)

    @Value("\${s3service.url}")
    private val endpoint: String = "default"
    @Value("\${s3service.bucketName}")
    private val bucketName: String = "default"
    @Value("\${s3service.access-key}")
    private val accessKey: String = "default"
    @Value("\${s3service.secret-key}")
    private val secretKey: String = "default"
    @Value("\${mediashare.url}")
    private val mediasharePath: String = "default"

    fun uploadFilesToS3(files: List<FileApiModel>) : HttpStatus {
        LOG.info("UploadFilesToS3 executing for files: $files")

        try {
            val minioClient = MinioClient.builder()
                .endpoint("http://$endpoint")
                .credentials(accessKey, secretKey)
                .build()

            val found = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build())
            if (!found) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build())
            }

            files.forEach { (fileContent, filePath, fileKey) ->
                val putObjectArgs = PutObjectArgs.builder()
                    .bucket(bucketName)
                    .`object`("$filePath/$fileKey")
                    .stream(ByteArrayInputStream(fileContent), fileContent.size.toLong(), -1)
                    .build()
                minioClient.putObject(putObjectArgs)
                LOG.info("File '$filePath' was successfully loaded as object: '$filePath' into bucket '$bucketName'")
            }

            return HttpStatus.OK
        } catch (e: MinioException) {
            throw SmartInternalErrorException(
                translationService.translate("error.docstorage.load.file.from.s3"),
                e.toCauseInfo()
            )
        } catch (e: Exception) {
            throw SmartInternalErrorException(
                translationService.translate("error.docstorage.load.file.from.s3"),
                e.toCauseInfo()
            )
        }
    }

    fun uploadFileToS3(fileContent: ByteArray, filePath: String, fileKey: String): HttpStatus {
        LOG.info("MinioS3Service.uploadFileToS3 executing for fileKey: $fileKey with path: $filePath")
        try {
            // Create a minioClient with the MinIO server playground, its access key and secret key.
            val minioClient = MinioClient.builder()
                .endpoint("http://$endpoint")
                .credentials(accessKey, secretKey)
                .build()

            val found = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build())
            if (!found) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build())
            }

            val putObjectArgs = PutObjectArgs.builder().bucket(bucketName).`object`("$filePath/$fileKey")
                .stream(ByteArrayInputStream(fileContent), fileContent.size.toLong(), -1).build()
            minioClient.putObject(putObjectArgs);
            LOG.info(
                "'$filePath' is successfully uploaded as object '$filePath' to bucket '$bucketName'."
            )
        } catch (e: MinioException) {
            throw SmartInternalErrorException(
                       translationService.translate("error.docstorage.load.file.from.s3"),
                       e.toCauseInfo()
                 )
            //println("Error occurred: $e")
            //println("HTTP trace: " + e.httpTrace())
        } catch (e: Exception) {
            throw SmartInternalErrorException(
                translationService.translate("error.docstorage.load.file.from.s3"),
                e.toCauseInfo()
            )
        }
        return HttpStatus.OK
    }

    fun deleteFileFromS3(filePath: String): HttpStatus {

        try {
            // Create a minioClient with the MinIO server playground, its access key and secret key.
            val minioClient = MinioClient.builder()
                .endpoint("http://$endpoint")
                .credentials(accessKey, secretKey)
                .build()

            val found = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build())
            if (!found) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build())
            }

            val objects: MutableList<DeleteObject> = mutableListOf()
            objects.add(DeleteObject(filePath))
            val removeObjectsArgs = RemoveObjectsArgs.builder().bucket(bucketName).objects(objects).build()
            val results: MutableIterable<Result<DeleteError>>? = minioClient.removeObjects(removeObjectsArgs)
            for (result in results!!) {
                LOG.error(
                    "'$filePath' error deleted as object '$filePath' from bucket '$bucketName'."
                )
            }

        } catch (e: MinioException) {
            throw SmartInternalErrorException(
                translationService.translate("error.docstorage.delete.file.to.s3"),
                e.toCauseInfo()
            )
        }
        return HttpStatus.OK
    }

    fun deleteFilesFromS3(fileList: List<String>): HttpStatus{
        try {
            // Create a minioClient with the MinIO server playground, its access key and secret key.
            val minioClient = MinioClient.builder()
                .endpoint("http://$endpoint")
                .credentials(accessKey, secretKey)
                .build()

            val found = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build())
            if (!found) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build())
            }

            val objects: MutableList<DeleteObject> = mutableListOf()
            fileList.forEach {
                objects.add(DeleteObject(it))
            }
            val removeObjectsArgs = RemoveObjectsArgs.builder().bucket(bucketName).objects(objects).build()
            val results: MutableIterable<Result<DeleteError>>? = minioClient.removeObjects(removeObjectsArgs)
            for (result in results!!) {
                LOG.error(
                    "'Error deleted files with paths:$fileList from bucket '$bucketName'."
                )
            }

        } catch (e: MinioException) {
            throw SmartInternalErrorException(
                translationService.translate("error.docstorage.delete.file.to.s3"),
                e.toCauseInfo()
            )
        }
        return HttpStatus.OK
    }

    fun downloadFileFromS3(filePath: String): ByteArray {
        try {
            val minioClient = MinioClient.builder()
                .endpoint("http://$endpoint")
                .credentials(accessKey, secretKey)
                .build()

            val inputStream = minioClient.getObject(
                GetObjectArgs.builder()
                    .bucket(bucketName)
                    .`object`(filePath)
                    .build()
            )

            val buffer = ByteArrayOutputStream()
            inputStream.use { input ->
                input.copyTo(buffer)
            }

            LOG.info("Successfully downloaded file from '$filePath' in bucket '$bucketName'.")
            return buffer.toByteArray()

        } catch (e: MinioException) {
            throw SmartInternalErrorException(
                translationService.translate("error.docstorage.download.file.from.s3"),
                e.toCauseInfo()
            )
        } catch (e: Exception) {
            throw SmartInternalErrorException(
                translationService.translate("error.docstorage.download.file.from.s3"),
                e.toCauseInfo()
            )
        }
    }

    fun uploadFileChunk(
        filePath: String,
        processUUID: String,
        fileChunk: FileChunkApiModel,
        fileChunkData: ByteArray
    ) {
        LOG.info("Uploading file chunk: processUUID=$processUUID, fileUUID=${fileChunk.fileUUID}, chunkNumber=${fileChunk.chunkNumber}, filePath=$filePath")
        minioClientErrorWrapper {
            val minioClient = MinioClient.builder()
                .endpoint("http://$endpoint")
                .credentials(accessKey, secretKey)
                .build()

            val chunkKey = "$filePath/temp/${fileChunk.fileUUID}.part${fileChunk.chunkNumber}"
            val putObjectArgs = PutObjectArgs.builder()
                .bucket(bucketName)
                .`object`(chunkKey)
                .stream(
                    fileChunkData.inputStream(),
                    fileChunkData.size.toLong(),
                    -1
                )
                .build()

            minioClient.putObject(putObjectArgs)
            LOG.info("Chunk successfully uploaded: chunkKey=$chunkKey, size=${fileChunkData.size} bytes")
        }
    }

    fun saveFilesFromChunks(
        processUUID: String,
        filePath: String,
        fileUUID: String,
        fileChunks: List<FileChunkApiModel>,
    ) {
        LOG.info("Saving file from chunks: processUUID=$processUUID, fileUUID=$fileUUID, filePath=$filePath, chunks=${fileChunks.size}")
        minioClientErrorWrapper {
            val minioClient = MinioClient.builder()
                .endpoint("http://$endpoint")
                .credentials(accessKey, secretKey)
                .build()

            val sourceObjects = fileChunks
                .map { fileChunk ->
                    val partKey = "$filePath/temp/${fileUUID}.part${fileChunk.chunkNumber}"
                    ComposeSource.builder()
                        .bucket(bucketName)
                        .`object`(partKey)
                        .build()
                }

            fileChunks
                .forEach { fileChunk ->
                    val fileChunkKey = "$filePath/$fileUUID.${fileChunk.fileName.substringAfterLast(".")}"
                    LOG.info("Starting chunk composition into object: fileChunkKey=$fileChunkKey")
                    minioClient.composeObject(
                        ComposeObjectArgs.builder()
                            .bucket(bucketName)
                            .`object`(fileChunkKey)
                            .sources(sourceObjects)
                            .build()
                    )
                    LOG.info("Chunk successfully composed: fileChunkKey=$fileChunkKey")
                }

            sourceObjects
                .forEach { source ->
                    minioClient.removeObject(
                        RemoveObjectArgs.builder()
                            .bucket(bucketName)
                            .`object`(source.`object`())
                            .build()
                    )
                }
        }
    }

    private fun <T> minioClientErrorWrapper(operation: () -> T): T {
        return try {
            operation()
        } catch (ex: MinioException) {
            throw SmartInternalErrorException("MinIO Error: ${ex.message}", ex.toCauseInfo())
        } catch (ex: IOException) {
            throw SmartInternalErrorException("I/O Error: ${ex.message}", ex.toCauseInfo())
        } catch (ex: Exception) {
            println(ex.message)
            throw SmartInternalErrorException("Unknown Error: ${ex.message}", ex.toCauseInfo())
        }
    }

    //http://127.0.0.1:9000/mobile-content/7cf26bd4-36e5-408e-ac96-9beae95caf53/publication/file/5f6d4a74-3741-44d1-942f-271dbee30557.jpg
//
    //@Value("\${s3service.prefix}")
    //private val s3prefix = "s3"
//
    ///**
    // * Базовый метод выгрузки файла из S3
    // */
    //@Throws(Exception::class)
    //fun loadFileFromS3(filePath: String, fileKey: String): ByteArray {
//
    //    val filePathS3 = "$s3prefix/$filePath"
    //    val awsCreds = BasicAWSCredentials(accessKey, secretKey)
    //    val endpoint = "http://$bucketName.$url"
    //    var content = byteArrayOf()
    //    LOG.info("Create client S3 with BasicAWSCredentials")
//
    //    val s3Client = AmazonS3ClientBuilder
    //        .standard()
    //        .withPathStyleAccessEnabled(true)
    //        .withCredentials(AWSStaticCredentialsProvider(awsCreds))
    //        .withEndpointConfiguration(AwsClientBuilder.EndpointConfiguration(endpoint, CLIENT_REGION))
    //        .build()
//
    //    try {
    //        val s3Object = s3Client.getObject(filePathS3, fileKey)
    //        val s3is = s3Object.getObjectContent()
    //        content = s3is.readBytes()
    //    } catch (ex: Exception) {
    //        throw SmartInternalErrorException(
    //            translationService.translate("error.docstorage.load.file.from.s3"),
    //            ex.toCauseInfo()
    //        )
    //    }
    //    return content
    //}
//
    ///**
    // * Базовый метод загрузки файла на S3
    // */
    //@Throws(Exception::class)
    //fun uploadFileToS3(fileContent: ByteArray, filePath: String, fileKey: String): Int {
    //    val presignedURL = generatePresignedURL(filePath, fileKey, HttpMethod.PUT)
    //    val connection = presignedURL.openConnection() as HttpURLConnection
    //    connection.requestMethod = "PUT"
    //    connection.doOutput = true
    //    try {
    //        val outputStream = DataOutputStream(connection.outputStream)
    //        outputStream.write(fileContent)
    //        outputStream.flush()
    //    } catch (ex: Exception) {
    //        throw SmartInternalErrorException(
    //            translationService.translate("error.docstorage.load.file.from.s3"),
    //            ex.toCauseInfo()
    //        )
    //    }
    //    return connection.responseCode
    //}
//
    ///**
    // * Generate redirect header for nginx service for download file
    // */
    //@Throws(Exception::class)
    //fun generateDownloadPresignedHeaders(filePath: String, fileKey: String): HttpHeaders {
    //    val presignedURL = generatePresignedURL(filePath, fileKey, HttpMethod.GET)
    //    val headers = HttpHeaders()
    //    headers.add(ACCEL_REDIRECT, presignedURL.path + "?" + presignedURL.query)
    //    headers.add("Content-Disposition", "attachment")
    //    headers.contentType = when (fileKey.substringAfter(".")) {
    //        "ogg" -> MediaType("audio", "ogg")
    //        "wav" -> MediaType("audio", "vnd.wave")
    //        "csv" -> MediaType("text", "csv")
    //        "xlsx" -> MediaType("application", "xls")
    //        // default content-type for nginx
    //        else -> MediaType("application", "octet-stream")
    //    }
//
    //    LOG.info("X-Accel-Redirect: ${presignedURL.path}?${presignedURL.query}")
    //    return headers
    //}
//
    ////AWS4-HMAC-SHA256 Credential=WN594Y5KAVLCWY8ZTX3M/20181009/us-east-1/execute-api/aws4_request, SignedHeaders=cache-control;content-type;host;postman-token;x-amz-date, Signature=21cecbf1d230965ba705a54d291d012aed850d34f134697e5cc3aeffd56edfcb
    //@Throws(Exception::class)
    //fun generatePresignedURL(filePath: String, fileKey: String, httpMethod: HttpMethod): URL {
//
    //    val filePathS3 = "$s3prefix/$filePath"
    //    val awsCreds = BasicAWSCredentials(accessKey, secretKey)
    //    val endpoint = "http://$bucketName.$url"
//
    //    LOG.info("Create client S3 with BasicAWSCredentials")
//
    //    val s3Client = AmazonS3ClientBuilder
    //        .standard()
    //        .withPathStyleAccessEnabled(true)
    //        .withCredentials(AWSStaticCredentialsProvider(awsCreds))
    //        .withEndpointConfiguration(AwsClientBuilder.EndpointConfiguration(endpoint, CLIENT_REGION))
    //        .build()
//
    //    LOG.info("Generating pre-signed URL.")
    //    val generatePresignedUrlRequest = GeneratePresignedUrlRequest(filePathS3, fileKey)
    //        .withMethod(httpMethod)
    //        .withExpiration(getExpirationTime(60)) // expire after one hour.
//
    //    return s3Client.generatePresignedUrl(generatePresignedUrlRequest)
    //}
//
    //private fun getExpirationTime(minutes: Int): Date {
    //    val expiration = Date()
    //    expiration.time += 1000 * 60 * minutes
    //    return expiration
    //}
//
    fun getMediaSharePath(): String {
        return mediasharePath
    }

}
