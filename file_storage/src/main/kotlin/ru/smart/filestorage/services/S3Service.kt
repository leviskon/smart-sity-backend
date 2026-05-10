package ru.smart.filestorage.services

//import com.amazonaws.auth.AWSStaticCredentialsProvider
//import com.amazonaws.auth.BasicAWSCredentials
//import com.amazonaws.client.builder.AwsClientBuilder
//import com.amazonaws.services.s3.AmazonS3ClientBuilder
//import com.amazonaws.services.s3.model.GeneratePresignedUrlRequest
import org.apache.logging.log4j.LogManager
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpHeaders
//import com.amazonaws.HttpMethod
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import ru.smart.common.SmartInternalErrorException
import ru.smart.common.TranslationService
import ru.smart.common.rpc.toCauseInfo
import java.io.DataOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.*

@Service
class S3Service(
    val translationService: TranslationService
) {

    //private val LOG = LogManager.getLogger(S3Service::class.java)
//
    //val CLIENT_REGION = "us-east-1"
    //val ACCEL_REDIRECT = "X-Accel-Redirect"
//
    //@Value("\${s3service.url}")
    //private val url: String = "default"
    //@Value("\${s3service.bucketName}")
    //private val bucketName: String = "default"
    //@Value("\${s3service.access-key}")
    //private val accessKey: String = "default"
    //@Value("\${s3service.secret-key}")
    //private val secretKey: String = "default"
    //@Value("\${mediashare.url}")
    //private val mediasharePath: String = "default"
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
    //fun getMediaSharePath(): String {
    //    return mediasharePath
    //}

}
